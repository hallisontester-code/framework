package uteis;

import java.util.Locale;
import java.util.Random;

import org.springframework.util.StringUtils;

import com.github.javafaker.Faker;
import com.github.javafaker.Name;

public class GeradorNomes {
	private static final String ALFABETO = "abcdfghjklmnopqrstvwxyz";
	private static final String VOGAIS = "aeiou";
	private static Faker faker = Faker.instance(Locale.forLanguageTag("pt-BR"));

	/**
	 * Gera nomes completos com sobrenomes
	 * @return String com nome composto
	 */
	public static String getFullName() {
		return faker.name().nameWithMiddle();		
	}
	
	/**
	 * Gera nomes limitados ao tamanho informado
	 * @param limite de caracteres
	 * @return
	 */
	public static String getFullName(int limite){
		
		StringBuilder builder = new StringBuilder();
		builder.append(faker.name().firstName());
		
		while (builder.length() < limite) {
			builder.append(" " + faker.name().lastName());
		}		
		return builder.toString().substring(0, limite);	
	}	

	/**
	 * Gera nomes conforme os parametros informados
	 * @param qtdNomes
	 * @param minLetras (quantidade minima de caracteres)
	 * @param maxLetras (quantidade maxima de caracteres)
	 * @return
	 */
	public static String getFullName(int qtdNomes, int minLetras, int maxLetras) {
		StringBuilder builder = new StringBuilder();
		
		while (qtdNomes > 0) {
			builder.append(getSingleName(new Random().ints(minLetras, maxLetras).findAny().getAsInt()));
			if(--qtdNomes > 0)
				builder.append(" ");
		}		
		return builder.toString();		
	}
	
	/**
	 * Gera nome simples com 1 parte
	 * @return
	 */
	public static String getSingleName() {
		return faker.name().firstName();	
	}
	
	/**
	 * Gera nome simples com 1 parte
	 * @param limit (quantidade de caracteres)
	 * @return
	 */
	public static String getSingleName(int limit) {
		StringBuilder builder = new StringBuilder();
		while (limit > 0) {
			builder.append(ALFABETO.charAt(
					(int)(Math.random()*ALFABETO.length())));
			builder.append(VOGAIS.charAt(
					(int)(Math.random()*VOGAIS.length())));
			limit-=2;
		}	
		return StringUtils.capitalize(builder.toString());
	}
	
	public static Name getObjectName(){
		return faker.name();	
	}
}
