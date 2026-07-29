package uteis;

import javax.swing.text.MaskFormatter;

/**
 *  Classe para geracao de CNPJ com ou sem mascara
 */
public final class GeradorCNPJ {
	
	/**
	 * Gerar um numero de CNPJ valido.<br>
	 * Um numero de CNPJ que e valido nao significa que exista.
	 * 
	 * @return CNPJ gerado.
	 */
	public static String geraCNPJComMask() {
		StringBuilder iniciais = new StringBuilder();
		Integer numero;
		for (int i = 0; i < 12; i++) {
			numero = Integer.valueOf((int) (Math.random() * 10));
			iniciais.append(numero.toString());
		}
		return formatar(iniciais.toString() + gerarDigitoVerificador(iniciais.toString()));
	}
	
	public static String geraCNPJSemMask() {
		StringBuilder iniciais = new StringBuilder();
		Integer numero;
		for (int i = 0; i < 12; i++) {
			numero = Integer.valueOf((int) (Math.random() * 10));
			iniciais.append(numero.toString());
		}
		return (iniciais.toString() + gerarDigitoVerificador(iniciais.toString()));
	}
	public static String formatar(String cnpj) {
//		StringBuilder s = new StringBuilder();
//		String soNumeros = cnpj;
		
		String formatado = "";
		
//		s.append(soNumeros.substring(0, 2));
//		s.append(".");
//		s.append(soNumeros.substring(2, 5));
//		s.append(".");
//		s.append(soNumeros.substring(5, 8));
//		s.append("/");
//		s.append(soNumeros.substring(8, 12));
//		s.append("-");
//		s.append(soNumeros.substring(12, 14));
		
	    try{
			MaskFormatter mf = new MaskFormatter("##.###.###/####-##");  
			mf.setValueContainsLiteralCharacters(false);
			formatado = mf.valueToString(cnpj);
       	}catch(Exception ex){
       		ex.printStackTrace();
       	}
	    
//		return s.toString();
	    return formatado;
	}
	
	/**
	 * Dado um conjunto de 12 numeros, gerar um digito verificador.
	 * 
	 * @param cnpj CNPJ com 12 numeros.
	 * @return digito verificador.
	 * @author Carlos Henrique
	 */
	private static String gerarDigitoVerificador(String cnpj) {
		return obterDVBase10(cnpj, false, 2);
	}
	
	@SuppressWarnings("unused")
	private static String obterDVBase10 (String fonte, boolean dezPorX) {
		char subUm = '0';
		if (dezPorX) {
			subUm = 'X';
		}
		return obterDVBaseParametrizada(fonte, 10, '0', subUm);		
	}
	/**
	 * Calcular um digito verificador a partir de uma sequencia de numeros
	 * enviada.
	 * O maior peso usado atinge a base, retorna a 2
	 * 
	 * @param fonte sequencia de numeros para calculo do DV
	 * @param base Valor da base que se deseja usar para o calculo do DV
	 * @param subZero Caracter que deve substituir o resultado quando o resto for 0
	 * @param subUm Caracter que deve substituir o resultado quando o resto for 1
	 * @return DV gerado.
	 */
	private static String obterDVBaseParametrizada (String fonte, int base,
			char subZero, char subUm) {
		int peso = 2;
		int dv = 0;
		for (int i = fonte.length() - 1; i >= 0; i--) {
			dv += Integer.parseInt(fonte.substring(i, i + 1)) * peso;
			if (peso == base - 1) {
				peso = 2;
			} else {
				peso++;
			}
		}
		dv = dv % 11;
		if (dv > 1) {
			return String.valueOf(11 - dv);
		} else if (dv == 1) {
			return String.valueOf(subUm);
		}
		return String.valueOf(subZero);
		
	}
	
	private static String obterDVBase10 (String fonte, boolean dezPorX, int quantidadeDigitos) {
		char subUm = '0';
		if (dezPorX) {
			subUm = 'X';
		}
		return obterDVBaseParametrizada(fonte, 10, '0', subUm, quantidadeDigitos);
	}
	
	private static String obterDVBaseParametrizada (String fonte, int base,
			char subZero, char subUm, int quantidadeDigitos) {
		if (quantidadeDigitos > 1) {
			String parcial = obterDVBaseParametrizada(fonte, base, subZero, subUm);
			return parcial + obterDVBaseParametrizada(fonte + parcial, base, subZero, subUm, --quantidadeDigitos);
		} else {
			return obterDVBaseParametrizada(fonte, base, subZero, subUm);
		}
	}
}