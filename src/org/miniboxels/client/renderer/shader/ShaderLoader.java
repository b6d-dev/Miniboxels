package org.miniboxels.client.renderer.shader;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;

public class ShaderLoader {
    public static String load(String source) {
        StringBuilder builder = new StringBuilder();
        InputStream stream = ShaderLoader.class.getResourceAsStream(source);
        if (stream == null) {
            throw new RuntimeException("Unable to load shader file: " + source);
        } else {
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(stream))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    builder.append(line).append("\n");
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
            return builder.toString();
        }
    }
}
