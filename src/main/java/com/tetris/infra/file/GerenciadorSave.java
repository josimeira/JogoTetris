package com.tetris.infra.file;

import com.tetris.domain.Partida;

import java.io.*;

/**
 * Gerencia o salvamento e carregamento de partidas
 */
public class GerenciadorSave {
    
    private static final String SAVE_DIR = "saves";
    private static final String SAVE_FILE = "partida_salva.dat";
    
    public GerenciadorSave() {
        criarDiretorioSeNaoExistir();
    }
    
    private void criarDiretorioSeNaoExistir() {
        File dir = new File(SAVE_DIR);
        if (!dir.exists()) {
            dir.mkdirs();
        }
    }
    
    /**
     * Salva a partida atual em arquivo
     */
    public boolean salvarPartida(Partida partida) {
        File file = new File(SAVE_DIR, SAVE_FILE);
        
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(file))) {
            oos.writeObject(partida);
            System.out.println("Partida salva com sucesso em: " + file.getAbsolutePath());
            return true;
        } catch (IOException e) {
            System.err.println("Erro ao salvar partida: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
    
    /**
     * Carrega a partida salva
     */
    public Partida carregarPartida() {
        File file = new File(SAVE_DIR, SAVE_FILE);
        
        if (!file.exists()) {
            System.out.println("Nenhuma partida salva encontrada.");
            return null;
        }
        
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(file))) {
            Partida partida = (Partida) ois.readObject();
            System.out.println("Partida carregada com sucesso!");
            return partida;
        } catch (IOException | ClassNotFoundException e) {
            System.err.println("Erro ao carregar partida: " + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }
    
    /**
     * Verifica se existe uma partida salva
     */
    public boolean existePartidaSalva() {
        File file = new File(SAVE_DIR, SAVE_FILE);
        return file.exists();
    }
    
    /**
     * Deleta a partida salva
     */
    public boolean deletarPartidaSalva() {
        File file = new File(SAVE_DIR, SAVE_FILE);
        if (file.exists()) {
            return file.delete();
        }
        return false;
    }
}