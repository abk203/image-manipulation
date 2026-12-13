package com.imagetool.image.metadata;

import com.imagetool.config.AppProperties;
import com.imagetool.image.model.ImageMetadata;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbEnhancedClient;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbTable;
import software.amazon.awssdk.enhanced.dynamodb.Key;
import software.amazon.awssdk.enhanced.dynamodb.TableSchema;
import software.amazon.awssdk.enhanced.dynamodb.model.QueryConditional;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;

@Repository
@Profile("aws")
public class DynamoDbMetadataRepository implements MetadataRepository {

    private final DynamoDbTable<ImageMetadataItem> table;

    public DynamoDbMetadataRepository(DynamoDbEnhancedClient client, AppProperties props) {
        this.table = client.table(props.aws().imagesTable(), TableSchema.fromBean(ImageMetadataItem.class));
    }

    @Override
    public void save(ImageMetadata metadata) {
        table.putItem(ImageMetadataItem.from(metadata));
    }

    @Override
    public Optional<ImageMetadata> find(String userId, String imageId) {
        return Optional.ofNullable(table.getItem(key(userId, imageId))).map(ImageMetadataItem::toModel);
    }

    @Override
    public List<ImageMetadata> findAll(String userId) {
        QueryConditional byUser = QueryConditional.keyEqualTo(Key.builder().partitionValue(userId).build());
        return table.query(byUser).items().stream()
                .map(ImageMetadataItem::toModel)
                .sorted(Comparator.comparing(ImageMetadata::createdAt).reversed())
                .toList();
    }

    @Override
    public void delete(String userId, String imageId) {
        table.deleteItem(key(userId, imageId));
    }

    private static Key key(String userId, String imageId) {
        return Key.builder().partitionValue(userId).sortValue(imageId).build();
    }
}
