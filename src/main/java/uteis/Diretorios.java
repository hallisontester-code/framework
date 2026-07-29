package uteis;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

import exception.AutomacaoBusinessException;

/**
 * Classe para buscar em diretorios arquivos especificos, e possivel limitar/especificar a busca em um diretorio ou nenhum 
 */
public class Diretorios {
    /**
     * Busca recursivamente um arquivo com nome exato no diretório informado.
     *
     * @param directoryPath Caminho inicial da busca.
     * @param fileName Nome do arquivo a buscar (ex.: file.txt).
     * @return Caminho absoluto do arquivo, se encontrado; null caso contrário.
     */
    private static String buscarArquivoRecursivamente(String directoryPath, String fileName) {
    	Log.info("Localizando arquivo: " + fileName);

    	Path dirPath = Paths.get(directoryPath);
        if (Files.isDirectory(dirPath)) {
	        try (var paths = Files.walk(dirPath)) {
	            return paths
	                    .filter(Files::isRegularFile)
	                    .filter(path -> path.getFileName().toString().equalsIgnoreCase(fileName))
	                    .filter(path -> !path.toString().contains(File.separator + "bin" + File.separator))
	                    .map(path -> path.toAbsolutePath().toString())
	                    .findFirst()
	                    .orElse(null);
	        } catch (IOException e) {
	            Log.info("Erro ao buscar arquivo em:  " + directoryPath + "\n\n");
	            return null;
	        }
        }else {	
        	throw new AutomacaoBusinessException("Diretório inválido: " + directoryPath);
        }
    }

    /**
     * Busca um arquivo dentro do diretório src do projeto.
     *
     * @param arquivo Nome do arquivo com extensão (ex.: file.txt).
     * @return Caminho absoluto do arquivo.
     * @throws AutomacaoBusinessException caso o arquivo não seja encontrado.
     */
    public static String getPathArquivo(String arquivo) {
        return getPathArquivo("src", arquivo);
    }

    /**
     * Busca um arquivo dentro do diretório especificado.
     *
     * @param dir Diretório inicial da busca.
     * @param arquivo Nome do arquivo com extensão (ex.: file.txt).
     * @return Caminho absoluto do arquivo.
     * @throws AutomacaoBusinessException caso o arquivo não seja encontrado.
     */
    public static String getPathArquivo(String dir, String arquivo) {
        if (dir == null || arquivo == null) {
        	throw new AutomacaoBusinessException("Diretório e arquivo não podem ser nulos.");
        }

        String foundPath = buscarArquivoRecursivamente(dir, arquivo);
        if (foundPath == null) {
            throw new AutomacaoBusinessException("Arquivo não encontrado: " + arquivo + " no diretório: " + dir);
        }
        Log.info("Arquivo localizado: " + foundPath);
        return foundPath;
    }

	
}