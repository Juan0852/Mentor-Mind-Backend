package com.mentormind.backend.entities.enums;

public enum ProgrammingLanguage {

    PYTHON("Python"),
    JAVA("Java"),
    C("C"),
    CPP("C++"),
    CSHARP("C#"),
    JAVASCRIPT("JavaScript"),
    HTML("Html"),
    CSS("Css");

    private final String displayName;

    ProgrammingLanguage(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
