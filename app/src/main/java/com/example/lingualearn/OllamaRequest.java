package com.example.lingualearn;

public class OllamaRequest {
    String model;
    String prompt;
    boolean stream;

    public OllamaRequest(String model, String prompt, boolean stream) {
        this.model = model;
        this.prompt = prompt;
        this.stream = stream;
    }
}
