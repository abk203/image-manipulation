package com.imagetool.auth;

import com.imagetool.config.AppProperties;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbEnhancedClient;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbTable;
import software.amazon.awssdk.enhanced.dynamodb.Expression;
import software.amazon.awssdk.enhanced.dynamodb.Key;
import software.amazon.awssdk.enhanced.dynamodb.TableSchema;
import software.amazon.awssdk.enhanced.dynamodb.model.PutItemEnhancedRequest;
import software.amazon.awssdk.services.dynamodb.model.ConditionalCheckFailedException;

import java.time.Instant;
import java.util.Optional;

@Repository
@Profile("aws")
public class DynamoDbUserRepository implements UserRepository {

    private final DynamoDbTable<UserItem> table;

    public DynamoDbUserRepository(DynamoDbEnhancedClient client, AppProperties props) {
        this.table = client.table(props.aws().usersTable(), TableSchema.fromBean(UserItem.class));
    }

    @Override
    public Optional<UserAccount> findByUsername(String username) {
        UserItem item = table.getItem(Key.builder().partitionValue(username).build());
        if (item == null) return Optional.empty();
        return Optional.of(new UserAccount(item.getUsername(), item.getPasswordHash(), Instant.parse(item.getCreatedAt())));
    }

    @Override
    public boolean create(UserAccount user) {
        UserItem item = new UserItem();
        item.setUsername(user.username());
        item.setPasswordHash(user.passwordHash());
        item.setCreatedAt(user.createdAt().toString());
        try {
            // conditional put makes registration race-free
            table.putItem(PutItemEnhancedRequest.builder(UserItem.class)
                    .item(item)
                    .conditionExpression(Expression.builder().expression("attribute_not_exists(username)").build())
                    .build());
            return true;
        } catch (ConditionalCheckFailedException e) {
            return false;
        }
    }
}
