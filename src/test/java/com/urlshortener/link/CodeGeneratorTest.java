package com.urlshortener.link;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import java.util.Set;
import java.util.HashSet;

class CodeGeneratorTest {
    private final CodeGenerator codeGenerator = new CodeGenerator();

    @Test
    void generatesSevenBase62Characters(){
        String code = codeGenerator.generate();
        assertEquals(7, code.length());
        assertTrue(code.matches("[0-9a-zA-Z]+"));
    }

    @Test
    void generatesDifferentCodes(){
        Set<String> codes = new HashSet<>();
        for(int i=0;i<10000;i++){
            String code = codeGenerator.generate();
            assertTrue(code.matches("[0-9a-zA-Z]+"));
            codes.add(code);
        }
        assertEquals(10000, codes.size());
    }
}