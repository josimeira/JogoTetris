 
package com.tetris.infra.file;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.Properties;

public class GerenciadorConfig {
    
    private Properties props = new Properties();
    private String arquivoConfig = "config.properties";

    public void salvarConfig(String teclaEsquerda, String teclaDireita) {
        props.setProperty("tecla.esquerda", teclaEsquerda);
        props.setProperty("tecla.direita", teclaDireita);
        
        try (FileOutputStream out = new FileOutputStream(arquivoConfig)) {
            props.store(out, "Configurações do Jogo Tetris");
            System.out.println("Configurações salvas.");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public Properties carregarConfig() {
        try (FileInputStream in = new FileInputStream(arquivoConfig)) {
            props.load(in);
            System.out.println("Configurações carregadas.");
            System.out.println("Tecla Esquerda: " + props.getProperty("tecla.esquerda"));
        } catch (IOException e) {
            System.out.println("Arquivo de configuração não encontrado. Usando padrões.");
        }
        return props;
    }
}