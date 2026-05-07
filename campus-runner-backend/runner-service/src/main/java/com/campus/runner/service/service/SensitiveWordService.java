package com.campus.runner.service.service;

import java.util.List;

public interface SensitiveWordService {

    void loadSensitiveWords();

    boolean containsSensitiveWord(String text);

    String filterSensitiveWord(String text);

    List<String> getSensitiveWords(String text);
}
