package com.campus.runner.service.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.campus.runner.service.entity.SensitiveWord;
import com.campus.runner.service.mapper.SensitiveWordMapper;
import com.campus.runner.service.service.SensitiveWordService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import jakarta.annotation.PostConstruct;
import java.util.*;

@Service
public class SensitiveWordServiceImpl implements SensitiveWordService {

    @Autowired
    private SensitiveWordMapper sensitiveWordMapper;

    private Map<Character, Object> sensitiveWordMap = new HashMap<>();

    @PostConstruct
    @Override
    public void loadSensitiveWords() {
        List<SensitiveWord> words = sensitiveWordMapper.selectList(
                new LambdaQueryWrapper<SensitiveWord>().eq(SensitiveWord::getStatus, 1)
        );
        
        sensitiveWordMap = new HashMap<>();
        for (SensitiveWord word : words) {
            addWordToMap(word.getWord());
        }
    }

    @Override
    public boolean containsSensitiveWord(String text) {
        if (text == null || text.isEmpty()) {
            return false;
        }
        
        for (int i = 0; i < text.length(); i++) {
            int matchLength = checkSensitiveWord(text, i);
            if (matchLength > 0) {
                return true;
            }
        }
        return false;
    }

    @Override
    public String filterSensitiveWord(String text) {
        if (text == null || text.isEmpty()) {
            return text;
        }
        
        StringBuilder result = new StringBuilder(text);
        for (int i = 0; i < result.length(); i++) {
            int matchLength = checkSensitiveWord(result.toString(), i);
            if (matchLength > 0) {
                for (int j = i; j < i + matchLength; j++) {
                    result.setCharAt(j, '*');
                }
                i += matchLength - 1;
            }
        }
        return result.toString();
    }

    @Override
    public List<String> getSensitiveWords(String text) {
        List<String> words = new ArrayList<>();
        if (text == null || text.isEmpty()) {
            return words;
        }
        
        for (int i = 0; i < text.length(); i++) {
            int matchLength = checkSensitiveWord(text, i);
            if (matchLength > 0) {
                words.add(text.substring(i, i + matchLength));
                i += matchLength - 1;
            }
        }
        return words;
    }

    private void addWordToMap(String word) {
        Map<Character, Object> currentMap = sensitiveWordMap;
        for (int i = 0; i < word.length(); i++) {
            char c = word.charAt(i);
            Object obj = currentMap.get(c);
            if (obj == null) {
                Map<Character, Object> newMap = new HashMap<>();
                currentMap.put(c, newMap);
                currentMap = newMap;
            } else {
                currentMap = (Map<Character, Object>) obj;
            }
            if (i == word.length() - 1) {
                currentMap.put('\0', true);
            }
        }
    }

    @SuppressWarnings("unchecked")
    private int checkSensitiveWord(String text, int beginIndex) {
        Map<Character, Object> currentMap = sensitiveWordMap;
        int matchLength = 0;
        
        for (int i = beginIndex; i < text.length(); i++) {
            char c = text.charAt(i);
            Object obj = currentMap.get(c);
            if (obj == null) {
                break;
            }
            currentMap = (Map<Character, Object>) obj;
            matchLength++;
            
            if (currentMap.containsKey('\0')) {
                return matchLength;
            }
        }
        
        return 0;
    }
}
