package com.imagetool.image.metadata;

import com.imagetool.image.model.ImageMetadata;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbBean;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbPartitionKey;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbSortKey;

import java.time.Instant;

/** DynamoDB row: partition key userId, sort key imageId, so a user's images are one Query away. */
@DynamoDbBean
public class ImageMetadataItem {
    private String userId;
    private String imageId;
    private String name;
    private int width;
    private int height;
    private long sizeBytes;
    private String storageKey;
    private String parentId;
    private String operation;
    private String createdAt;

    public static ImageMetadataItem from(ImageMetadata m) {
        ImageMetadataItem i = new ImageMetadataItem();
        i.userId = m.userId();
        i.imageId = m.imageId();
        i.name = m.name();
        i.width = m.width();
        i.height = m.height();
        i.sizeBytes = m.sizeBytes();
        i.storageKey = m.storageKey();
        i.parentId = m.parentId();
        i.operation = m.operation();
        i.createdAt = m.createdAt().toString();
        return i;
    }

    public ImageMetadata toModel() {
        return new ImageMetadata(imageId, userId, name, width, height, sizeBytes, storageKey, parentId,
                operation, Instant.parse(createdAt));
    }

    @DynamoDbPartitionKey
    public String getUserId() { return userId; }
    public void setUserId(String v) { userId = v; }
    @DynamoDbSortKey
    public String getImageId() { return imageId; }
    public void setImageId(String v) { imageId = v; }
    public String getName() { return name; }
    public void setName(String v) { name = v; }
    public int getWidth() { return width; }
    public void setWidth(int v) { width = v; }
    public int getHeight() { return height; }
    public void setHeight(int v) { height = v; }
    public long getSizeBytes() { return sizeBytes; }
    public void setSizeBytes(long v) { sizeBytes = v; }
    public String getStorageKey() { return storageKey; }
    public void setStorageKey(String v) { storageKey = v; }
    public String getParentId() { return parentId; }
    public void setParentId(String v) { parentId = v; }
    public String getOperation() { return operation; }
    public void setOperation(String v) { operation = v; }
    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String v) { createdAt = v; }
}
