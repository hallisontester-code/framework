package uteis;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

import exception.AutomacaoBusinessException;

public class LeitorProperties {
    private final File arquivo;

    /**
     * Construtor.
     *
     * @param caminhoArquivo Caminho do arquivo properties.
     * @throws IllegalArgumentException se o arquivo não existir ou não for legível.
     */
    public LeitorProperties(String caminhoArquivo) {
        this.arquivo = new File(Diretorios.getPathArquivo(caminhoArquivo));

        if (!arquivo.exists() || !arquivo.isFile()) {
            throw new IllegalArgumentException("Arquivo não encontrado ou inválido: " + caminhoArquivo);
        }
    }

    /**
     * Lê o arquivo properties e retorna um objeto {@link Properties}.
     *
     * @return Properties carregadas do arquivo.
     * @throws AutomacaoBusinessException se ocorrer erro na leitura do arquivo.
     */
    public Properties getProperties() {
        Properties props = new Properties();

        try (InputStream fis = new FileInputStream(arquivo)) {
            props.load(fis);
        } catch (IOException e) {
            throw new AutomacaoBusinessException("Erro ao ler arquivo properties: " + arquivo.getAbsolutePath(), e);
        }

        return props;
    }
}