import java.time.Duration;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.HashOperations;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.stereotype.Component;

@Component
public class RedisCacheService {

    private final RedisTemplate<String, Object> redisTemplate;
    private final ValueOperations<String, Object> valueOperations;
    private final HashOperations<String, String, Object> hashOperations;
    private final Duration defaultTtl =  Duration.ofMinutes(10);

    public RedisCacheService(RedisTemplate<String, Object> redisTemplate) {
        this.redisTemplate = redisTemplate;
        this.valueOperations = redisTemplate.opsForValue();
        this.hashOperations = redisTemplate.opsForHash();
    }

    public <T> T getAndRefreshTtl(String key, Class<T> clazz) {
        Object cachedValue = valueOperations.get(key);

        if (cachedValue != null && clazz.isInstance(cachedValue)) {

            redisTemplate.expire(key, defaultTtl);

            return (T) cachedValue;
        }
        else {

            return null;
        }
    }

    public <T> T getAndRefreshTtl(String key, Class<T> clazz, Duration ttl) {
        Object cachedValue = valueOperations.get(key);

        if (cachedValue != null && clazz.isInstance(cachedValue)) {
            redisTemplate.expire(key, ttl);

            return (T) cachedValue;
        }
        else {
            return null;
        }
    }

    public <T> T get(String key, Class<T> clazz) {
        Object cachedValue = valueOperations.get(key);

        if (cachedValue != null && clazz.isInstance(cachedValue)) {
            return (T) cachedValue;
        }
        else {
            return null;
        }
    }

    public <T> void cacheObject(String key, T value) {
        valueOperations.set(key, value,  defaultTtl);
    }

    public <T> void cacheObject(String key, T value, Duration ttl) {
        valueOperations.set(key, value, ttl);
    }


    //Hash
    public <T> T getHashObjectFieldAndRefreshTtl(String key, String fieldName, Class<T> clazz) {
        Object cachedValue = hashOperations.get(key, fieldName);

        if (cachedValue != null) {
            if (clazz == Long.class && cachedValue instanceof Number) {
                return (T) Long.valueOf(((Number) cachedValue).longValue());
            }

            if (clazz == Integer.class && cachedValue instanceof Number) {
                return (T) Integer.valueOf(((Number) cachedValue).intValue());
            }

            if (clazz.isEnum() && cachedValue instanceof String) {
                try {
                    T enumValue = (T) Enum.valueOf((Class<Enum>) clazz, (String) cachedValue);

                    redisTemplate.expire(key, defaultTtl);

                    return enumValue;
                } catch (IllegalArgumentException e) {
                    return null;
                }
            }

            if (clazz.isInstance(cachedValue)) {
                redisTemplate.expire(key, defaultTtl);

                return (T) cachedValue;
            }
        }
        return null;
    }

    public <T> T getHashObjectFieldAndRefreshTtl(String key, String fieldName, Class<T> clazz, Duration ttl) {
        Object cachedValue = hashOperations.get(key, fieldName);
        if (cachedValue != null) {
            if (clazz == Long.class && cachedValue instanceof Number) {
                return (T) Long.valueOf(((Number) cachedValue).longValue());
            }

            if (clazz == Integer.class && cachedValue instanceof Number) {
                return (T) Integer.valueOf(((Number) cachedValue).intValue());
            }

            if (clazz.isEnum() && cachedValue instanceof String) {
                try {
                    T enumValue = (T) Enum.valueOf((Class<Enum>) clazz, (String) cachedValue);

                    redisTemplate.expire(key, ttl);

                    return enumValue;
                } catch (IllegalArgumentException e) {
                    return null;
                }
            }

            if (clazz.isInstance(cachedValue)) {
                redisTemplate.expire(key, ttl);

                return (T) cachedValue;
            }
        }
        return null;
    }

    public <T> T getHashObjectField(String key, String fieldName, Class<T> clazz) {
        Object cachedValue = hashOperations.get(key, fieldName);

        if (cachedValue != null) {
            if (clazz == Long.class && cachedValue instanceof Number) {
                return (T) Long.valueOf(((Number) cachedValue).longValue());
            }

            if (clazz == Integer.class && cachedValue instanceof Number) {
                return (T) Integer.valueOf(((Number) cachedValue).intValue());
            }

            if (clazz.isEnum() && cachedValue instanceof String) {
                try {
                    T enumValue = (T) Enum.valueOf((Class<Enum>) clazz, (String) cachedValue);

                    return enumValue;
                } catch (IllegalArgumentException e) {
                    return null;
                }
            }

            if (clazz.isInstance(cachedValue)) {
                return (T) cachedValue;
            }
        }
        return null;
    }

    public <T> void cacheHashObjectFieldAndAddTtl(String key, String fieldName, T value, Duration ttl) {
        hashOperations.put(key, fieldName, value);
        redisTemplate.expire(key, ttl);
    }

    public <T> void cacheHashObjectFieldAndAddTtl(String key, String fieldName, T value) {
        hashOperations.put(key, fieldName, value);
        redisTemplate.expire(key, defaultTtl);
    }

    public void deleteHashObjectField(String key, String fieldName) {
        hashOperations.delete(key, fieldName);
    }

    //Common
    public void delete(String key) {
        redisTemplate.delete(key);
    }
}
