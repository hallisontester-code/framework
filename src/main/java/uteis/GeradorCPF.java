package uteis;

import java.util.ArrayList;

import javax.swing.text.MaskFormatter;

/**
 * Classe para geracao de CPF com ou sem mascara
 *
 */
public final class GeradorCPF {
	private static ArrayList<Integer> listaAleatoria;
	private static ArrayList<Integer> listaNumMultiplicados;

	/**
	 * //Metodo para geracao de um numero aleatorio entre 0 e 9
	 * 
	 * @param URL
	 * @param arquivoJSON
	 */
	private static int geraNumAleatorio() {

		int numero = (int) (Math.random() * 10);

		return numero;
	}

	private static ArrayList<Integer> geraCPFParcial() {
		listaAleatoria = new ArrayList<Integer>();
		for (int i = 0; i < 9; i++) {
			listaAleatoria.add(geraNumAleatorio());
		}

		return listaAleatoria;
	}

	private static ArrayList<Integer> geraPrimeiroDigito() {
		listaNumMultiplicados = new ArrayList<Integer>();
		int primeiroDigito;
		int totalSomatoria = 0;
		int restoDivisao;
		int peso = 10;

		for (int item : listaAleatoria) {
			listaNumMultiplicados.add(item * peso);

			peso--;
		}

		for (int item : listaNumMultiplicados) {
			totalSomatoria += item;
		}

		restoDivisao = (totalSomatoria % 11);

		if (restoDivisao < 2) {
			primeiroDigito = 0;
		} else {
			primeiroDigito = 11 - restoDivisao;
		}

		listaAleatoria.add(primeiroDigito);

		return listaAleatoria;
	}

	private static ArrayList<Integer> geraSegundoDigito() {
		listaNumMultiplicados = new ArrayList<Integer>();
		int segundoDigito;
		int totalSomatoria = 0;
		int restoDivisao;
		int peso = 11;

		for (int item : listaAleatoria) {
			listaNumMultiplicados.add(item * peso);

			peso--;
		}

		for (int item : listaNumMultiplicados) {
			totalSomatoria += item;
		}

		restoDivisao = (totalSomatoria % 11);

		if (restoDivisao < 2) {
			segundoDigito = 0;
		} else {
			segundoDigito = 11 - restoDivisao;
		}

		listaAleatoria.add(segundoDigito);

		return listaAleatoria;
	}

	/**
	 * Metodo para Geracao de CPF com mascara (14 digitos com a mascara)
	 * 
	 * @return CPF valido com mascara
	 */
	public static String geraCPFComMask() {

		geraCPFParcial();
		geraPrimeiroDigito();
		geraSegundoDigito();

		String cpf = "";
		String texto = "";

		for (int item : listaAleatoria) {
			texto += item;
		}

		cpf = formatar(texto);

		return cpf;
	}

	/**
	 * Metodo para Geracao de CPF sem mascara (11 digitos)
	 * 
	 * @return CPF valido sem mascara
	 */
	public static String geraCPFSemMask() {

		geraCPFParcial();
		geraPrimeiroDigito();
		geraSegundoDigito();

		String texto = "";

		for (int item : listaAleatoria) {
			texto += item;
		}
		return texto;
	}

	public static String formatar(String cpf) {

		String formatado = "";

		try {
			MaskFormatter mf = new MaskFormatter("###.###.###-##");
			mf.setValueContainsLiteralCharacters(false);
			formatado = mf.valueToString(cpf);
		} catch (Exception ex) {
			ex.printStackTrace();
		}

		return formatado;
	}
}
