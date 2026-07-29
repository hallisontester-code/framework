package uteis;

import java.text.DecimalFormat;
import java.text.NumberFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;

import javax.swing.text.MaskFormatter;

/**
 * Metodo para gerar codigos de barras
 */
public class GeradorCodigoBarras {

	public static final String COBRANCA = "COBRANCA";
	public static final String ARRECADACAO = "ARRECADACAO";
	private static SimpleDateFormat format = new SimpleDateFormat();
	private static MaskFormatter mascara = new MaskFormatter();

	public static void main(String[] args) {
		// TITULOS
		System.out.println("Linha Digitavel: " + gerarCodigoBarrasTituloOutrosBancos("00/00/0000", 0.0));
		// ARRECADACOES
//		System.out.println("Linha Digitavel: " + gerarCodigoBarrasGPS("26/12/2016", 50.03));
		System.out.println("Linha Digitavel: " + gerarCodigoBarrasDAS("20/08/2019", 50.90));
//		System.out.println("Linha Digitavel: " + gerarCodigoBarrasFgts("28/12/2016", 50.05));
//		System.out.println("Linha Digitavel: " + gerarCodigoBarrasDarf("17/02/2018", 50.06));
		System.out.println("Linha Digitavel: " + gerarCodigoBarrasSaneatins(50.03)); // Agua/Luz/Telefone
//		System.out.println("Linha Digitavel: " + gerarCodigoBarrasInfraero(1000.0));
	}

	/**
	 * Metodo para gerar codigos de barras outros bancos
	 */
	public static String gerarCodigoBarrasTituloOutrosBancos(String vencimento, Double valor) {
		try {
			String mask = "AAAAA-AAAAA-AAAAA-AAAAAA-AAAAA-AAAAAA-A-AAAAAAAAAAAAAA";
			mascara.setMask(mask);
			mascara.setValueContainsLiteralCharacters(false);

			NumberFormat nf = NumberFormat.getInstance();
			nf.setMinimumFractionDigits(2);

			String valorSemDecimal = nf.format(valor).replace(".", "").replace(",", "");

			StringBuilder codigoBarras = new StringBuilder();
			codigoBarras.append("237");// 237 ou 070 --brb
			codigoBarras.append("9"); // moeda

			String dias = null;

			if (vencimento.equals("00/00/0000")) {
				dias = "0000";
				codigoBarras.append(dias);

			} else {
				Long qtdeDias = calculaFatorVencimento(vencimento);
				codigoBarras.append(qtdeDias);
				dias = qtdeDias.toString();
			}

			codigoBarras.append(preencheEsquerda(valorSemDecimal, '0', 10));
			codigoBarras.append("0999259700099999900009990"); // campo livre

			String dvGeral = calculaDVmodulo11(codigoBarras.toString(), 2, 9, COBRANCA);

			String parte1 = codigoBarras.substring(0, 4);
			parte1 += codigoBarras.substring(18, 23);
			String parte2 = codigoBarras.substring(23, 33);
			String parte3 = codigoBarras.substring(33, 43);
			String parte4 = codigoBarras.substring(4, 18);

			System.out.println("-- Boleto Outros Bancos --");
			System.out.println("Valor: " + valor + " | Vencimento: " + vencimento + " | Fator de Vencimento: " + dias);
			System.out.println(
					"codigo de Barras: " + (codigoBarras.substring(0, 4) + dvGeral + codigoBarras.substring(4)));

			StringBuilder linhaDigitavel = new StringBuilder();
			linhaDigitavel.append(parte1);
			linhaDigitavel.append(calculaDVmodulo10(parte1));
			linhaDigitavel.append(parte2);
			linhaDigitavel.append(calculaDVmodulo10(parte2));
			linhaDigitavel.append(parte3);
			linhaDigitavel.append(calculaDVmodulo10(parte3));
			linhaDigitavel.append(dvGeral);
			linhaDigitavel.append(parte4);

			// System.out.println("Boleto Bancario com formater: " +
			// mascara.valueToString(linhaDigitavel).toString());
			return linhaDigitavel.toString() + "\n";
		} catch (Exception ex) {
			ex.printStackTrace();
			return null;
		}
	}

	public static String gerarCodigoBarrasInfraero(Double valor) {
		try {
			String mask = "AAAAAAAAAAAA-AAAAAAAAAAAA-AAAAAAAAAAAA-AAAAAAAAAAAA";
			mascara.setMask(mask);
			mascara.setValueContainsLiteralCharacters(false);
			NumberFormat nf = NumberFormat.getInstance();
			nf.setMinimumFractionDigits(2);

			String valorSemDecimal = nf.format(valor).replace(".", "").replace(",", "");

			StringBuilder codigoBarras = new StringBuilder();
			codigoBarras.append("867");
			codigoBarras.append(preencheEsquerda(valorSemDecimal, '0', 11));
			codigoBarras.append("00352294002507694030001000000");
			System.out.println("-- Arrecadacao Infraero --");
			System.out.println("Valor: " + valor);
			String codigoBarrasCompleto = geraCodigoArrecadacao(codigoBarras);
			System.out.println("Linha Digitavel Formatada: " + mascara.valueToString(codigoBarrasCompleto));

			return codigoBarrasCompleto + "\n";
		} catch (Exception ex) {
			ex.printStackTrace();
			return null;
		}
	}

	public static String gerarCodigoBarrasSaneatins(Double valor) {
		try {
			NumberFormat nf = NumberFormat.getInstance();
			nf.setMinimumFractionDigits(2);

			String valorSemDecimal = nf.format(valor).replace(".", "").replace(",", "");

			StringBuilder codigoBarras = new StringBuilder();
			codigoBarras.append("826");
			codigoBarras.append(preencheEsquerda(valorSemDecimal, '0', 11));
			// codigoBarras.append("01070097137201004160000000009");
			codigoBarras.append("00080097137201004160000000009");

			System.out.println("-- Arrecadacao Agua/Luz/Telefone --");
			System.out.println("Valor: " + valor);
			return geraCodigoArrecadacao(codigoBarras) + "\n";

		} catch (Exception ex) {
			ex.printStackTrace();
			return null;
		}
	}

	public static String gerarCodigoBarrasGPS(String competencia, Double valor) {
		try {
			format.applyPattern("MM/yyyy");
			Date dtVencimento = format.parse(competencia);

			NumberFormat nf = NumberFormat.getInstance();
			nf.setMinimumFractionDigits(2);

			String valorSemDecimal = nf.format(valor).replace(".", "").replace(",", "");

			StringBuilder codigoBarras = new StringBuilder();
			codigoBarras.append("858");
			codigoBarras.append(preencheEsquerda(valorSemDecimal, '0', 11));
			codigoBarras.append("0270"); // conv�nio
			codigoBarras.append("1007"); // codigo pagamento 4308
			// http://www.previdencia.gov.br/como-preencher-a-guia/
			codigoBarras.append("03059635500252"); // identificador
			format.applyPattern("yyyyMM");
			codigoBarras.append(format.format(dtVencimento)); // competencia
			// yyyyMM
			codigoBarras.append("8");

			System.out.println("-- Arrecadacao GPS --");
			System.out.println("Valor: " + valor + " | Vencimento: " + competencia);
			return geraCodigoArrecadacao(codigoBarras) + "\n";
		} catch (Exception ex) {
			ex.printStackTrace();
			return null;
		}
	}

	public static String gerarCodigoBarrasDAS(String vencimento, Double valor) {
		try {
			format.applyPattern("dd/MM/yyyy");
			Date dtVencimento = format.parse(vencimento);

			NumberFormat nf = NumberFormat.getInstance();
			nf.setMinimumFractionDigits(2);

			String valorSemDecimal = nf.format(valor).replace(".", "").replace(",", "");

			StringBuilder codigoBarras = new StringBuilder();
			codigoBarras.append("858");
			codigoBarras.append(preencheEsquerda(valorSemDecimal, '0', 11));
			codigoBarras.append("0328");

			format.applyPattern("yy");
			codigoBarras.append(format.format(dtVencimento));

			format.applyPattern("D");
			codigoBarras.append(preencheEsquerda(format.format(dtVencimento), '0', 3));

			codigoBarras.append("07081904241100772035"); // 07201831061866671253

			System.out.println("-- Arrecadacao DAS --");
			System.out.println("Valor: " + valor + " | Vencimento: " + vencimento);
			return geraCodigoArrecadacao(codigoBarras) + "\n";
		} catch (Exception ex) {
			ex.printStackTrace();
			return null;
		}
	}

	public static String gerarCodigoBarrasFgts(String vencimento, Double valor) {
		try {
			format.applyPattern("dd/MM/yyyy");
			Date dtVencimento = format.parse(vencimento);

			NumberFormat nf = NumberFormat.getInstance();
			nf.setMinimumFractionDigits(2);

			String valorSemDecimal = nf.format(valor).replace(".", "").replace(",", "");

			StringBuilder codigoBarras = new StringBuilder();
			codigoBarras.append("858");
			codigoBarras.append(preencheEsquerda(valorSemDecimal, '0', 11));
			codigoBarras.append("0180");
			format.applyPattern("yyMMdd");
			codigoBarras.append(format.format(dtVencimento));
			codigoBarras.append("5221800380221740001");

			System.out.println("-- Arrecadacao FGTS --");
			System.out.println("Valor: " + valor + " | Vencimento: " + vencimento);
			return geraCodigoArrecadacao(codigoBarras) + "\n";
		} catch (Exception ex) {
			ex.printStackTrace();
			return null;
		}
	}

	public static String gerarCodigoBarrasDarf(String vencimento, Double valor) {
		try {

			NumberFormat nf = NumberFormat.getInstance();
			nf.setMinimumFractionDigits(2);

			String valorSemDecimal = nf.format(valor).replace(".", "").replace(",", "");

			StringBuilder codigoBarras = new StringBuilder();
			codigoBarras.append("856");
			codigoBarras.append(preencheEsquerda(valorSemDecimal, '0', 11));
			codigoBarras.append("0153");
			codigoBarras.append(calcularDiaNoAno(vencimento));
			codigoBarras.append("178840071000132777365");
			System.out.println("-- Arrecadacao DARF --");
			System.out.println("Valor: " + valor + " | Vencimento: " + vencimento);
			return geraCodigoArrecadacao(codigoBarras) + "\n";
		} catch (Exception ex) {
			ex.printStackTrace();
			return null;
		}
	}

	public static int buscaDataDarf(Date dataVencimento) throws ParseException {

		format.applyPattern("dd/MM/yyyy");
		Date dataRef = format.parse("13/10/2011");

		if (dataVencimento.after(dataRef)) {
			return 1286 + diferencaEmDias(dataRef, dataVencimento);
		} else if (dataVencimento.before(dataRef)) {
			return 1286 - diferencaEmDias(dataVencimento, dataRef);
		} else {
			return 1286;
		}

	}

	public static int diferencaEmDias(Date dataInicial, Date dataFinal) {
		double result = 0;
		long diferenca = dataFinal.getTime() - dataInicial.getTime();
		double diferencaEmDias = (diferenca / 1000) / 60 / 60 / 24; // resultado
		// �
		// diferen�a
		// entre as
		// datas em
		// dias
		long horasRestantes = (diferenca / 1000) / 60 / 60 % 24; // calcula as
		// horas
		// restantes
		result = diferencaEmDias + (horasRestantes / 24d); // transforma as
		// horas restantes
		// em fra��o de dias

		return (int) result;
	}

	private static String geraCodigoArrecadacao(StringBuilder codigoBarras) throws Exception {

//		StringBuilder codigoBarras = new StringBuilder();
//				codigoBarras.append("8360000002036200052869111158046611158041904");
		StringBuilder result = new StringBuilder();

		String tipoDv = codigoBarras.substring(2, 3);

		String dvGeral = null;

		if (tipoDv.equals("6") || tipoDv.equals("7")) {
			dvGeral = calculaDVmodulo10(codigoBarras.toString());
		} else if (tipoDv.equals("8") || tipoDv.equals("9")) {
			dvGeral = calculaDVmodulo11(codigoBarras.toString(), 2, 9, ARRECADACAO);
		} else {
			throw new Exception("Falha - Tipo de moeda invalido, posicao 3 do codigo de barras!");
		}

		codigoBarras.insert(3, dvGeral);
		System.out.println("codigo de Barras:  " + codigoBarras);

		String parte1 = codigoBarras.substring(0, 11);
		String parte2 = codigoBarras.substring(11, 22);
		String parte3 = codigoBarras.substring(22, 33);
		String parte4 = codigoBarras.substring(33, 44);

		if (tipoDv.equals("6") || tipoDv.equals("7")) {
			result.append(parte1);
			result.append(calculaDVmodulo10(parte1));
			result.append(parte2);
			result.append(calculaDVmodulo10(parte2));
			result.append(parte3);
			result.append(calculaDVmodulo10(parte3));
			result.append(parte4);
			result.append(calculaDVmodulo10(parte4));
		} else if (tipoDv.equals("8") || tipoDv.equals("9")) {
			result.append(parte1);
			result.append(calculaDVmodulo11(parte1, 2, 9, ARRECADACAO));
			result.append(parte2);
			result.append(calculaDVmodulo11(parte2, 2, 9, ARRECADACAO));
			result.append(parte3);
			result.append(calculaDVmodulo11(parte3, 2, 9, ARRECADACAO));
			result.append(parte4);
			result.append(calculaDVmodulo11(parte4, 2, 9, ARRECADACAO));
		} else {
			throw new Exception("Falha - Tipo de moeda invalido, posicao 3 do codigo de barras!");
		}

		return result.toString();
	}

	public static String calculaDVmodulo10(String codigoBarras) {
		StringBuffer cb = new StringBuffer(codigoBarras);
		cb.reverse();

		int num = 0;
		int multiplicador = 2;
		String result = "";
		int soma = 0;
		int dv = 0;

		for (int count = 0; count < cb.length(); count++) {
			num = Integer.parseInt(cb.substring(count, count + 1));
			result += num * multiplicador--;

			if (multiplicador == 0) {
				multiplicador = 2;
			}
		}

		for (int count = 0; count < result.length(); count++) {
			soma += Integer.parseInt(result.substring(count, count + 1));
		}

		int resto = soma % 10;

		if (resto != 0) {
			dv = 10 - resto;
		}

		return String.valueOf(dv);
	}

	private static String calculaDVmodulo11(String codigoBarras, int fatorInicial, int fatorFinal,
			String tipoCodigoBarras) {
		StringBuffer cb = new StringBuffer(codigoBarras);
		cb.reverse();

		int num = 0;
		int multiplicador = fatorInicial;
		int soma = 0;
		int dv = 0;

		for (int count = 0; count < cb.length(); count++) {
			num = Integer.parseInt(cb.substring(count, count + 1));
			soma += num * multiplicador++;

			if (multiplicador > fatorFinal) {
				multiplicador = fatorInicial;
			}
		}

		int resto = soma % 11;

		if (resto != 0 && resto != 1) {
			dv = 11 - resto;
		} else {
			if (COBRANCA.equals(tipoCodigoBarras)) {
				dv = 1;
			}
		}

		return String.valueOf(dv);
	}

	private static String preencheEsquerda(Object valor, char charPreencher, int tamanhoTotal) {
		StringBuilder result = new StringBuilder();
		result.append(valor);

		while (result.length() != tamanhoTotal) {
			result.insert(0, charPreencher);
		}

		return result.toString();
	}

	private static Long calculaFatorVencimento(String vencimento) {
		try {

			Calendar dataRef = Calendar.getInstance();
			dataRef.clear();
			dataRef.set(Calendar.DAY_OF_MONTH, 7);
			dataRef.set(Calendar.MONTH, Calendar.OCTOBER);
			dataRef.set(Calendar.YEAR, 1997);

			format.applyPattern("dd/MM/yyyy");
			Calendar dataVencimento = Calendar.getInstance();
			dataVencimento.setTime(format.parse(vencimento));

			Long milisDatRef = dataRef.getTimeInMillis();
			Long milisDatVenc = dataVencimento.getTimeInMillis();

			Long qtdeDias = (milisDatVenc - milisDatRef) / (24 * 60 * 60 * 1000);

			return qtdeDias;

		} catch (ParseException e) {
			e.printStackTrace();
			return null;
		}
	}

	public static String calcularDiaNoAno(String data) {

		Calendar dt = Calendar.getInstance();
		String dia, ano;

		try {
			dt.setTime((Date) new SimpleDateFormat("dd/MM/yyyy").parse(data));
		} catch (ParseException e1) {
			e1.printStackTrace();
		}
		ano = String.valueOf(dt.get(Calendar.YEAR)).substring(3, 4);
		dia = new DecimalFormat("#000").format(dt.get(Calendar.DAY_OF_YEAR));
		System.out.println(ano + dia);
		return ano + dia;
	}
}
