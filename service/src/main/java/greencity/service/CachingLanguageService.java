package greencity.service;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import greencity.dto.language.LanguageDTO;
import java.time.Duration;
import java.util.List;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Service;

/**
 * Decorator over {@link LanguageService} that caches the (rarely changing)
 * results of remote calls to the user service (ADR-002).
 */
@Service
@Primary
public class CachingLanguageService implements LanguageService {
    private static final String ALL_LANGUAGES_KEY = "all-languages";
    private static final String ALL_CODES_KEY = "all-codes";

    private final LanguageService delegate;
    private final Cache<String, List<LanguageDTO>> listCache;
    private final Cache<String, List<String>> codesCache;
    private final Cache<String, LanguageDTO> byCodeCache;

    /**
     * Creates decorator.
     *
     * @param delegate          real service that makes remote calls.
     * @param expirationMinutes cache time-to-live in minutes.
     */
    public CachingLanguageService(
        @Qualifier("languageServiceImpl") LanguageService delegate,
        @Value("${greencity.cache.language.expiration.time:60}") long expirationMinutes) {
        this.delegate = delegate;
        Duration ttl = Duration.ofMinutes(expirationMinutes);
        this.listCache = Caffeine.newBuilder().expireAfterWrite(ttl).maximumSize(1).build();
        this.codesCache = Caffeine.newBuilder().expireAfterWrite(ttl).maximumSize(1).build();
        this.byCodeCache = Caffeine.newBuilder().expireAfterWrite(ttl).maximumSize(100).build();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public List<LanguageDTO> getAllLanguages() {
        return listCache.get(ALL_LANGUAGES_KEY, key -> delegate.getAllLanguages());
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public LanguageDTO findByCode(String code) {
        if (code == null) {
            return delegate.findByCode(null);
        }
        return byCodeCache.get(code, delegate::findByCode);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public List<String> findAllLanguageCodes() {
        return codesCache.get(ALL_CODES_KEY, key -> delegate.findAllLanguageCodes());
    }
}
