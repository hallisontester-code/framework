package uteis;

import java.io.File;
import java.io.IOException;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.util.List;
import java.util.stream.Collectors;

import org.apache.commons.io.FileUtils;
import org.testng.internal.collections.Pair;

import exception.AutomacaoBusinessException;

public class FileUtil {
	static Path path;
	static File dirFile;
	static Charset charset = StandardCharsets.UTF_8;
	
	/**
	 * Criar arquivo, caso ja exista sera deletado e recriado em branco 
	 * @param pathAbsolute -> Informar o caminho completo, caso contrario usara o diretorio corrente
	 * @implSpec
	 * <br><b>Exemplo:</b>
	 * <br> FileUtil.create("tempFile.txt");  
	 */
	public static Path create(String pathAbsolute) {
		return create(pathAbsolute, true);
	}
	
	/**
	 * Usado para criar um arquivo
	 * @param pathAbsolute -> Informar o caminho completo, caso contrario usara o diretorio corrente
	 * @param delete -> informar ser quer remover caso exista
	 * @implSpec
	 * <br><b>Exemplo:</b>
	 * <br> FileUtil.create("tempFile.txt", true);  
	 */
	public static Path create(String pathAbsolute, boolean delete) {
		try {
			path = Paths.get(pathAbsolute).toAbsolutePath();
			if (delete) {
				delete(pathAbsolute);
			}
			Log.info("Criando arquivo no path: " + path);
			Files.createDirectories(path.getParent());
			Files.createFile(path);
		} catch (Exception e) {
			throw new AutomacaoBusinessException("Falha ao criar arquivo", e);			
		}
		return path;
	}
	
	/**
	 * Deletar arquivo
	 * @param pathAbsolute -> Informar o caminho completo, caso contrario usara o diretorio corrente
	 * @implSpec
	 * <br><b>Exemplo:</b>
	 * <br> FileUtil.delete("tempFile.txt");  
	 */	 
	public static Path delete(String pathAbsolute) {
		path = Paths.get(pathAbsolute).toAbsolutePath();
		Log.info("Removendo arquivo do path (se existir): " + path);

		try {
			Files.deleteIfExists(path);
		} catch (Exception e) {
			throw new AutomacaoBusinessException("Falha ao deletar arquivo", e);
		}		
		return path;
	}
	
	/**
	 * Deletar arquivos de um diretorio
	 * @param pathAbsolute -> Informar o caminho completo, caso contrario usara o diretorio corrente
	 * @implSpec
	 * <br><b>Exemplo:</b>
	 * <br> FileUtils.cleanDirectory("C:\home\download"));  
	 */	 
	public static void deleteDirectory(String pathAbsolute) {
		dirFile = new File(pathAbsolute);
		Log.info("Removendo arquivo do path (se existir): " + dirFile);

		try {
			FileUtils.cleanDirectory(dirFile);
		} catch (Exception e) {
			throw new AutomacaoBusinessException("Falha ao deletar arquivo", e);
		}
	}
	
	/**
	 * Copiar o arquivo para o destino informado
	 * @param file
	 * @param destiny
	 * @implSpec
	 * <br><b>Exemplo:</b>
	 * <br> FileUtil.copy("tempFile.txt", "C:\temp", "C:\home\test");  
	 */	 
	public static Path copy(String file, String destiny) {
		path = getAbsolutePath(file);
		Path pathDestiny = Paths.get(destiny + path.getFileName()).toAbsolutePath(); 
		Log.info("Copiando arquivo de " + path.getFileName() + " Para " + pathDestiny);

		try {
			Files.copy(path, pathDestiny);
		} catch (Exception e) {
			throw new AutomacaoBusinessException("Falha ao copiar arquivo", e);
		}
		return path;
	}
	
	/**
	 * Mover o arquivo para o destino informado
	 * @param file
	 * @param destiny
	 * @implSpec
	 * <br><b>Exemplo:</b>
	 * <br> FileUtil.move("tempFile.txt", "C:\\temp", "C:\\home\\test\\");  
	 */	 
	public static Path move(String file, String destiny) {
		path = getAbsolutePath(file);
		Path pathDestiny = Paths.get(destiny + path.getFileName()).toAbsolutePath(); 
		Log.info("Movendo arquivo de " + path.getFileName() + " Para " + pathDestiny);

		try {
			Files.move(path, pathDestiny);
		} catch (IOException e) {
			throw new AutomacaoBusinessException("Falha ao mover arquivo", e);
		}
		return path;
	}
	
	/**
	 * Obter o conteudo do arquivo
	 * @param file
	 * @implSpec
	 * <br><b>Exemplo:</b>
	 * <br> FileUtil.getContent("tempFile.txt");  
	 */
	public static List<String> getContent(String file){
		path = getAbsolutePath(file);
		try {
			Log.info("Lendo conteudo do arquivo: " + path);
			return Files.readAllLines(path);
		} catch (Exception e) {
			throw new AutomacaoBusinessException("Falha ao ler arquivo", e);
		}
	}
	
	/**
	 * Obter o conteudo do arquivo convertido em String
	 * @param file
	 * @implSpec
	 * <br><b>Exemplo:</b>
	 * <br> FileUtil.getContentToString("tempFile.txt");  
	 */
	public static String getContentToString(String file){
			return getContent(file).stream().collect(Collectors.joining("\n"));			
	}
	
	/**
	 * Definir o conteudo do arquivo, adicionando ao final do arquivo
	 * @param file
	 * @implSpec
	 * <br><b>Exemplo:</b>
	 * <br> FileUtil.setContent("tempFile.txt", "Teste Alfa");  
	 */
	public static void setContent(String file, String text) {
		setContent(file, "\n"+text, StandardOpenOption.APPEND);
	}
	
	/**
	 * Definir o conteudo do arquivo
	 * @param file
	 * @param text
	 * @param option -> informar o padrao de abertura do arquivo
	 * @see StandardOpenOption
	 * @implSpec
	 * <br><b>Exemplo:</b>
	 * <br> FileUtil.setContent("tempFile.txt", "Teste Alfa", StandardOpenOption.TRUNCATE_EXISTING);  
	 */
	public static void setContent(String file, String text, StandardOpenOption option) {
		path = getAbsolutePath(file);
		try {
			Log.info("Escrevendo no arquivo: " + path);
			Files.write(path, (text).getBytes(charset), option);
			
		} catch (Exception e) {
			throw new AutomacaoBusinessException("Falha ao escrever no arquivo", e);
		}
	}	
	
	/**
	 * Remove o texto da posicao indicada e grava no arquivo
	 * @param file
	 * @param init
	 * @param end
	 * @implSpec
	 * <br><b>Exemplo:</b>
	 * <br> FileUtil.removeTextPositions("tempFile.txt", 10, 50);
	 */
	public static String removeTextPositions(String file, int init, int end) {
		return removeTextPositions(file, Pair.of(init, end));
	}
	
	/**
	 * Remove o texto conforme o conjunto posicoes informados (Informar em pares - Inicio e fim do corte)
	 * @param file
	 * @param pairs
	 * @implSpec
	 * <br><b>Exemplo:</b>
	 * <br> FileUtil.removeTextPositions("tempFile.txt",  Pair.of(10, 50),  Pair.of(80, 110));
	 */
	@SafeVarargs
	public static String removeTextPositions(String file, Pair<Integer, Integer>... pairs){
		String contentToString = getContentToString(file);
		Log.info("Removendo trecho do arquivo: " + path);

		for (Pair<Integer, Integer> pair : pairs) {		
			contentToString = contentToString.substring(0, pair.first()-1) 
							+ contentToString.substring(pair.second(), contentToString.length());
		}
		setContent(file, contentToString, StandardOpenOption.TRUNCATE_EXISTING);
		return contentToString;
	}
	
	/**
	 * Remove o texto especificado do arquivo
	 * @param file
	 * @param text
	 * @implSpec
	 * <br><b>Exemplo:</b>
	 * <br>FileUtil.removeText("tempFile.txt", "SELENIUM");
	 */
	public static String removeText(String file, String text) {
		return replaceContent(file, Pair.of(text, ""));
	}
	
	/**
	 * Altera todas as incidencias texto informado pelo novo valor informado 
	 * @param file
	 * @param oldText
	 * @param newText
	 * @implSpec
	 * <br><b>Exemplo:</b>
	 * <br>FileUtil.replaceContent("tempFile.txt", "SELENIUM", "AUTOMATION");
	 */
	public static String replaceContent(String file, String oldText, String newText) {
		return replaceContent(file, Pair.of(oldText, newText));
	}	
	
	/**
	 * Altera todas as incidencias textos informados pelos novos valores informados (Informar em pares - oldText e newText) 
	 * @param file
	 * @param pairs
	 * @implSpec
	 * <br><b>Exemplo:</b>
	 * <br> FileUtil.replaceContent("tempFile.txt", Pair.of("HARRY", "CARLOS"), Pair.of("AUTOMATION", "SELENIUM"));
	 */
	public static String replaceContent(String file, Pair<?,?>... pairs) {
		String contentToString = getContentToString(file);
		Log.info("Alterando arquivo: " + path);

		try {
			for (Pair<?, ?> pair : pairs) {
				contentToString = contentToString.replaceAll(pair.first().toString(), pair.second().toString());
			}			
			Files.write(path, contentToString.getBytes(charset), StandardOpenOption.TRUNCATE_EXISTING);
			
		} catch (Exception e) {
			throw new AutomacaoBusinessException("Falha ao escrever no arquivo", e);
		}
		return contentToString;
	}
	
	/**
	 * Verifica se o caminho informado e absoluto, se nao busca o caminho dentro do diretorios src ate a raiz
	 * @param file
	 * @return
	 */
	public static Path getAbsolutePath(String file) {
		path = Paths.get(file);
		if(!path.isAbsolute()) 
			path = Paths.get(Diretorios.getPathArquivo(file));	
		return path;
	}
	
}
