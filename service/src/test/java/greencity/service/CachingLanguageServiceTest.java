package greencity.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import greencity.dto.language.LanguageDTO;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class CachingLanguageServiceTest {
    @Mock
    private LanguageService delegate;
    private CachingLanguageService cachingService;

    @BeforeEach
    void setUp() {
        cachingService = new CachingLanguageService(delegate, 60);
    }

    @Test
    void getAllLanguagesCallsDelegateOnlyOnce() {
        List<LanguageDTO> languages = List.of(new LanguageDTO(1L, "en", "English"));
        when(delegate.getAllLanguages()).thenReturn(languages);

        assertEquals(languages, cachingService.getAllLanguages());
        assertEquals(languages, cachingService.getAllLanguages());

        verify(delegate, times(1)).getAllLanguages();
    }

    @Test
    void findAllLanguageCodesCallsDelegateOnlyOnce() {
        when(delegate.findAllLanguageCodes()).thenReturn(List.of("en", "ua"));

        cachingService.findAllLanguageCodes();
        List<String> second = cachingService.findAllLanguageCodes();

        assertEquals(List.of("en", "ua"), second);
        verify(delegate, times(1)).findAllLanguageCodes();
    }

    @Test
    void findByCodeCachesPerCode() {
        LanguageDTO en = new LanguageDTO(1L, "en", "English");
        LanguageDTO ua = new LanguageDTO(2L, "ua", "Ukrainian");
        when(delegate.findByCode("en")).thenReturn(en);
        when(delegate.findByCode("ua")).thenReturn(ua);

        assertEquals(en, cachingService.findByCode("en"));
        assertEquals(en, cachingService.findByCode("en"));
        assertEquals(ua, cachingService.findByCode("ua"));

        verify(delegate, times(1)).findByCode("en");
        verify(delegate, times(1)).findByCode("ua");
    }

    @Test
    void findByCodeDoesNotCacheNullResult() {
        when(delegate.findByCode("xx")).thenReturn(null);

        assertNull(cachingService.findByCode("xx"));
        assertNull(cachingService.findByCode("xx"));

        verify(delegate, times(2)).findByCode("xx");
    }

    @Test
    void findByCodeWithNullCodeDelegatesDirectly() {
        when(delegate.findByCode(null)).thenReturn(null);

        assertNull(cachingService.findByCode(null));

        verify(delegate).findByCode(null);
    }
}
