package uteis;

import java.util.Locale;
import java.util.Random;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

import org.apache.commons.lang.RandomStringUtils;
import org.apache.commons.lang.math.RandomUtils;

import com.github.javafaker.Faker;

/** Classe para geracao de dados genericos */
public class DataFactory {

	private static Faker faker = Faker.instance(Locale.forLanguageTag("pt-BR"));

	/**
	 * Obtem um identificador randomico
	 * 
	 * @return numero de UUID
	 */
	public static String getUUID() {
		return UUID.randomUUID().toString().substring(0, UUID.randomUUID().toString().length() - 2);
	}

	/**
	 * Obtem o numero de conta com o padrao do BACEN
	 * 
	 * @return numero de conta
	 */
	public static String getConta() {
		return String.valueOf(new Random().ints(1, 99999999).findAny().getAsInt());
	}

	/**
	 * Obtem o numero de agencia com o padrao do BACEN
	 * 
	 * @return numero agencia
	 */
	public static String getAgencia() {
		return String.valueOf(new Random().ints(1000, 9999).findAny().getAsInt());
	}

	/**
	 * Obtem um valor financeiro no padrao norte americano
	 * 
	 * @param min, max
	 * @return valor no formato XX.XX
	 */
	public static String getValor_US(double min, double max) {
		return MaskFormatterUtil.formatValueMonetary(ThreadLocalRandom.current().nextDouble(min, max), Locale.US,
				false);
	}

	/**
	 * Obtem um valor financeiro no padrao brasileiro
	 * 
	 * @param min, max
	 * @return valor no formato XX,XX
	 */
	public static String getValor(double min, double max) {
		String value = MaskFormatterUtil.formatValue(ThreadLocalRandom.current().nextDouble(min, max));
		return value.equals("0,00") ? getValor(min, max) : value;
	}

	/**
	 * Obtem um valor financeiro no padrao brasileiro
	 * 
	 * @param min, max
	 * @return valor no formato XX,XX
	 */
	public static String getValorMonetary(double min, double max) {
		return MaskFormatterUtil.formatValueMonetary(ThreadLocalRandom.current().nextDouble(min, max),
				Locale.forLanguageTag("pt-BR"));
	}

	/**
	 * Obtem um conjunto de palavras aleatorias com o tamanho especificado
	 * 
	 * @param length
	 * @return
	 */
	public static String getDinamicText(int length) {
		return faker.lorem().fixedString(length);
	}

	/**
	 * Obtem um numero de telefone sem formatacao
	 * 
	 * @return padrao +55619XXXXXXXX
	 */
	public static String getTelefone() {
		return "+55619" + ThreadLocalRandom.current().nextInt(10000000, 100000000);
	}

	/**
	 * Obtem um numero de celular
	 * 
	 * @return padrao (61) 9XXXX-XXXX
	 */
	public static String getCelular() {
		return faker.phoneNumber().cellPhone();
	}

	/**
	 * Obtem um email dinamico
	 * 
	 * @return email generico
	 */
	public static String getEmail() {
		return faker.internet().emailAddress();
	}

	/**
	 * Obtem um conjunto de caracteres randomico
	 * 
	 * @param max
	 * @return String alfanumerica randomica
	 */
	public static String getStringRandomica(int max) {
		return RandomStringUtils.randomAlphanumeric(max);
	}

	/**
	 * Obtem um conjunto de caracteres randomico
	 * 
	 * @param min, max
	 * @return Qrcode
	 */
	public static String getStringDynamic(int min, int max) {
		return RandomStringUtils.randomAlphanumeric(new Random().ints(min, max).findAny().getAsInt());
	}

	/**
	 * Retorna um booleano generico
	 * 
	 * @return
	 */
	public static boolean getBooleanRandomica() {
		return RandomUtils.nextBoolean();
	}

	/**
	 * Retorna um numero inteiro aleatorio
	 * 
	 * @param min
	 * @param max
	 * @return numero inteiro
	 */
	public static int getNumAleatorio(int min, int max) {
		return RandomUtils.nextInt(max) + min;
	}

	/**
	 * Retorna o objeto Faker para uso em demais instrucoes nao tratadas
	 * 
	 * @implNote <b>Exemplo:</b>
	 *           <p>
	 *           DataFactory.getFaker().address().state();
	 *           <p>
	 *           DataFactory.getFaker().internet().image();
	 * @return Faker object
	 */
	public static Faker getFaker() {
		return faker;
	}
}
