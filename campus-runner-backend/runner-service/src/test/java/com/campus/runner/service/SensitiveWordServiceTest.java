package com.campus.runner.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.campus.runner.service.entity.SensitiveWord;
import com.campus.runner.service.mapper.SensitiveWordMapper;
import com.campus.runner.service.service.impl.SensitiveWordServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SensitiveWordServiceTest {

    @Mock
    private SensitiveWordMapper sensitiveWordMapper;

    @InjectMocks
    private SensitiveWordServiceImpl sensitiveWordService;

    @BeforeEach
    void setUp() {
        SensitiveWord word1 = new SensitiveWord();
        word1.setId(1L);
        word1.setWord("代考");
        word1.setStatus(1);

        SensitiveWord word2 = new SensitiveWord();
        word2.setId(2L);
        word2.setWord("代课");
        word2.setStatus(1);

        SensitiveWord word3 = new SensitiveWord();
        word3.setId(3L);
        word3.setWord("作弊");
        word3.setStatus(1);

        when(sensitiveWordMapper.selectList(any(LambdaQueryWrapper.class)))
                .thenReturn(Arrays.asList(word1, word2, word3));
        
        sensitiveWordService.loadSensitiveWords();
    }

    @Test
    void testContainsSensitiveWord_True() {
        assertTrue(sensitiveWordService.containsSensitiveWord("有人代考吗"));
        assertTrue(sensitiveWordService.containsSensitiveWord("帮忙代课"));
        assertTrue(sensitiveWordService.containsSensitiveWord("考试作弊"));
    }

    @Test
    void testContainsSensitiveWord_False() {
        assertFalse(sensitiveWordService.containsSensitiveWord("代取快递"));
        assertFalse(sensitiveWordService.containsSensitiveWord("帮忙买东西"));
        assertFalse(sensitiveWordService.containsSensitiveWord("正常任务"));
    }

    @Test
    void testFilterSensitiveWord() {
        String result = sensitiveWordService.filterSensitiveWord("有人代考吗？帮忙代课！");
        assertEquals("有人**吗？帮忙**！", result);
    }

    @Test
    void testFilterSensitiveWord_NoMatch() {
        String result = sensitiveWordService.filterSensitiveWord("代取快递任务");
        assertEquals("代取快递任务", result);
    }

    @Test
    void testGetSensitiveWords() {
        List<String> words = sensitiveWordService.getSensitiveWords("代考和代课都是违规的");
        assertEquals(2, words.size());
        assertTrue(words.contains("代考"));
        assertTrue(words.contains("代课"));
    }

    @Test
    void testGetSensitiveWords_Empty() {
        List<String> words = sensitiveWordService.getSensitiveWords("这是正常文本");
        assertTrue(words.isEmpty());
    }
}
