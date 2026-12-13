# Lightbox: image manipulation and enhancement

Full-stack image editor. Spring Boot (Java 17) REST API, React (Vite) frontend, AWS S3 for image
files, DynamoDB for metadata and users, JWT authentication.

## Run it locally (no AWS needed)

The default `local` profile keeps users, metadata and images in memory, so you can run everything
straight away. Data is lost when the server stops.

```bash
# terminal 1
cd backend
mvn spring-boot:run          # http://localhost:8080

# terminal 2
cd frontend
npm install
npm run dev                  # http://localhost:5173 (proxies /api to :8080)
```

Tests and coverage:

```bash
cd backend
mvn verify                   # report: target/site/jacoco/index.html
```

## Run against AWS

1. Create the resources (names are the defaults in `application.yml`):

```bash
aws s3api create-bucket --bucket image-tool-images --region us-east-1
aws s3api put-public-access-block --bucket image-tool-images \
  --public-access-block-configuration BlockPublicAcls=true,IgnorePublicAcls=true,BlockPublicPolicy=true,RestrictPublicBuckets=true

aws dynamodb create-table --table-name image-tool-images \
  --attribute-definitions AttributeName=userId,AttributeType=S AttributeName=imageId,AttributeType=S \
  --key-schema AttributeName=userId,KeyType=HASH AttributeName=imageId,KeyType=RANGE \
  --billing-mode PAY_PER_REQUEST

aws dynamodb create-table --table-name image-tool-users \
  --attribute-definitions AttributeName=username,AttributeType=S \
  --key-schema AttributeName=username,KeyType=HASH \
  --billing-mode PAY_PER_REQUEST
```

S3 bucket names are global, so you'll likely need your own name; set it with `APP_S3_BUCKET`.

2. Start the backend with the `aws` profile. Credentials come from the standard AWS chain
   (`aws configure`, environment variables, or an instance role).

```bash
export SPRING_PROFILES_ACTIVE=aws
export APP_JWT_SECRET="$(openssl rand -base64 48)"
export APP_S3_BUCKET=your-bucket-name
mvn spring-boot:run
```

For LocalStack, also set `APP_AWS_ENDPOINT=http://localhost:4566`.

## Architecture

```
React (Vite)  ──HTTP/JSON + PNG──▶  Controllers (web)          thin: HTTP <-> service calls
                                     │
                                     ▼
                                   ImageService                rules: ownership, limits, mask/split, lineage
                                     │          │          │
                    ImageStorage ◀───┘          │          └──▶ OperationRegistry ──▶ ImageOperation (x26)
                    ├ S3ImageStorage            │
                    └ InMemoryImageStorage      ▼
                                   MetadataRepository
                                   ├ DynamoDbMetadataRepository
                                   └ InMemoryMetadataRepository
```

**MVC.** Controllers handle HTTP only. `ImageService` holds the business rules. Storage, metadata
and operations are separate models behind interfaces. The React app is the view.

**SOLID, concretely.**
- *Single responsibility:* encoding (`ImageCodec`), binary storage, metadata, composition
  (`Compositor`) and each operation are separate classes.
- *Open/closed:* add an operation by implementing `ImageOperation` and adding it to
  `Operations.all()`. Nothing else changes; the frontend builds its controls from
  `GET /api/operations`.
- *Liskov:* every operation passes the same contract tests (`OperationContractTest`), and the
  in-memory and AWS repositories are interchangeable.
- *Interface segregation:* `ImageStorage` and `MetadataRepository` expose only what the service uses.
- *Dependency inversion:* `ImageService` depends on interfaces; Spring profiles choose the implementation.

**Security.** Passwords are BCrypt-hashed. Tokens are HS256 JWTs with an expiry. Every metadata
lookup is keyed by the authenticated user (DynamoDB partition key `userId`), so one user can't
read another's images even by guessing ids; they get a 404. S3 objects are private and encrypted
at rest (SSE-S3). File names are sanitised; uploads are capped at 20 MB and 40 megapixels.

## Operations (26)

| Group | Operations |
| --- | --- |
| Colour | red, green, blue, value, intensity and luma components; sepia; invert; colour correct |
| Tone | brightness; contrast; threshold; posterize; levels adjust; Floyd–Steinberg dither; Haar-wavelet compression |
| Filters | Gaussian blur; sharpen; emboss; Sobel edge detection |
| Size and orientation | flip horizontal; flip vertical; rotate; bilinear scale; crop |
| Analysis | RGB histogram chart |

Two modifiers work with any operation that keeps the image size:
- **Masking:** pass `maskImageId`; the edit applies only where the mask is dark.
- **Split preview:** the UI overlays before and after with a draggable divider. The API also
  accepts `splitPercent` to produce a split image server-side.

## API

All `/api/images` routes need `Authorization: Bearer <token>`.

| Method | Path | Body | Returns |
| --- | --- | --- | --- |
| POST | `/api/auth/register` | `{username, password}` | `{token, username, expiresInSeconds}` |
| POST | `/api/auth/login` | `{username, password}` | same |
| GET | `/api/operations` | | operation list with parameter ranges |
| POST | `/api/images` | multipart `file` | image metadata |
| GET | `/api/images` | | your images, newest first |
| GET | `/api/images/{id}` | | metadata |
| GET | `/api/images/{id}/content` | | PNG |
| POST | `/api/images/{id}/preview` | `{operation, params?, maskImageId?, splitPercent?}` | PNG (nothing saved) |
| POST | `/api/images/{id}/apply` | same | metadata of the new image (`parentId` = source) |
| DELETE | `/api/images/{id}` | | 204 |

Errors use RFC 7807 problem JSON with a readable `detail`.

## Tests

354 JUnit 5 test cases across 9 classes (parameterised cases counted individually, as Maven reports them):
operation contract tests run 9 properties against all 26 operations; unit tests check exact pixel
results for colour, tone, filter and geometry operations, the Haar round trip, masking and split;
`ImageServiceTest` covers ownership, lineage and validation; `JwtServiceTest` covers expiry and
tampering; `ApiIntegrationTest` runs full HTTP flows through Spring Security with MockMvc.
