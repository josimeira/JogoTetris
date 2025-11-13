package com.tetris.infra.file;

import javax.sound.sampled.*;
import java.io.IOException;
import java.net.URL;

/**
 * Classe responsável por gerenciar a reprodução de áudio em loop (música de fundo).
 * Usa a Java Sound API (necessita de arquivos .wav).
 */
public class GerenciadorDeAudio {

    private static final String MUSICA_FUNDO = "/tetris_bg.wav";
    private static Clip clip;

    /**
     * Inicia a reprodução da música de fundo em loop, se ainda não estiver tocando.
     */
    public static void tocarMusicaFundo() {
        if (clip != null && clip.isRunning()) {
            return; // Já está tocando
        }
        
        try {
            // Tenta carregar o recurso (o arquivo .wav)
            URL audioUrl = GerenciadorDeAudio.class.getResource(MUSICA_FUNDO);
            
            if (audioUrl == null) {
                System.err.println("ERRO: Ficheiro de áudio não encontrado. Certifique-se de que " + MUSICA_FUNDO + " está na pasta src/main/resources/");
                return;
            }

            AudioInputStream audioInputStream = AudioSystem.getAudioInputStream(audioUrl);
            
            // Abre o Clip de áudio
            clip = AudioSystem.getClip();
            clip.open(audioInputStream);
            
            // Inicia a reprodução em loop contínuo
            clip.loop(Clip.LOOP_CONTINUOUSLY);
            
        } catch (UnsupportedAudioFileException | IOException | LineUnavailableException e) {
            System.err.println("Erro ao reproduzir áudio: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Para a reprodução da música de fundo.
     */
    public static void pararMusicaFundo() {
        if (clip != null && clip.isRunning()) {
            clip.stop();
            clip.close();
        }
    }
}
