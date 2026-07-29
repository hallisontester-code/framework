package uteis;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.text.ParseException;
import java.util.Locale;

import javax.swing.text.MaskFormatter;

import org.apache.commons.lang.WordUtils;

public class MaskFormatterUtil{
		static MaskFormatter format;
	
/**
 * Formata valores conforme mascara 
 * <table border=1 summary="Caracteres validos para uso como mascara">
 * <tr>
 *    <th>Character&nbsp;</th>
 *    <th><p style="text-align:left">Description</p></th>
 * </tr>
 * <tr>
 *    <td>#</td>
 *    <td>Any valid number, uses <code>Character.isDigit</code>.</td>
 * </tr>
 * <tr>
 *    <td>'</td>
 *    <td>Escape character, used to escape any of the
 *       special formatting characters.</td>
 * </tr>
 * <tr>
 *    <td>U</td><td>Any character (<code>Character.isLetter</code>). All
 *        lowercase letters are mapped to upper case.</td>
 * </tr>
 * <tr><td>L</td><td>Any character (<code>Character.isLetter</code>). All
 *        upper case letters are mapped to lower case.</td>
 * </tr>
 * <tr><td>A</td><td>Any character or number (<code>Character.isLetter</code>
 *       or <code>Character.isDigit</code>)</td>
 * </tr>
 * <tr><td>?</td><td>Any character
 *        (<code>Character.isLetter</code>).</td>
 * </tr>
 * <tr><td>*</td><td>Anything.</td></tr>
 * <tr><td>H</td><td>Any hex character (0-9, a-f or A-F).</td></tr>
 * </table>	
 * 
 * @param mask
 * @param value
 * @return
 * 
 * <p><b>Exemplos:</b> <br>MaskFormatterUtil.format("1234567", "##-###-##");
 *  <br>MaskFormatterUtil.format("71721231344", "###.###.###-##");
 *  <br>MaskFormatterUtil.format("abc123DEF456ghi789", "AAAAAA/AAA-AAA/A.A.A.A.A.A");
 *  <br>MaskFormatterUtil.format("C@r10$", "***_**_*");
 */
	public static String format(String value, String mask) {
		try {			
			format = new MaskFormatter(mask);
			format.setValueContainsLiteralCharacters(false);
			return format.valueToString(value);
		} catch (ParseException e) {
			Log.info(e.getMessage());			
		}
		return null;		
	}
	
	/**
	 * Ajusta a mascara do valor conforme a localidade e se deseja receber com o simbolo monetario
	 * @param value -> informar como String ou double, usar esse padrao 1300.00 ou "1300.00"
	 * @param locale -> informar a localidade, com classe Locale. <br>Exemplo: <br><code>new Locale("PT","BR")  ou new Locale("EN","US")</code>
	 * @param withMonetarySymbol -> informe se quer o retorno com R$ e $ ou somente o valor 
	 * @return
	 */
	public static String formatValueMonetary(Object value, Locale locale, boolean withMonetarySymbol) {
		if (withMonetarySymbol) {
			return formatValueMonetary(value, locale);
		}		
		return removeSimboloMonetario(formatValueMonetary(value, locale));
	}
	
	private static String removeSimboloMonetario(String valor) {
		return valor.replace("R$ ", "").replace("$", "");
	}
			
	/**
	 *  Ajusta a mascara do valor conforme a localidade
	 * @param value -> informar como String ou double, usar esse padrao 1300.00 ou "1300.00"
	 * @param locale -> informar a localidade, com classe Locale. <br>Exemplo: <br><code>new Locale("PT","BR")  ou new Locale("EN","US")</code>
	 * @return
	 */
	public static String formatValueMonetary(Object value, Locale locale) {
		return DecimalFormat.getCurrencyInstance(locale).format(new BigDecimal(value.toString()).setScale(2, RoundingMode.HALF_UP)).replace("\u00A0", " ");
	}
	
	/**
	 * Ajusta a mascara do valor no padrao BR e se deseja receber com o simbolo monetario (R$)
	 * @param value -> informar como String ou double, usar esse padrao 1300.00 ou "1300.00"
	 * @param withMonetarySymbol -> informe se quer o retorno com R$ e $ ou somente o valor 
	 * @return
	 */
	public static String formatValue(Object value) {
		return removeSimboloMonetario(formatValueMonetary(value, Locale.forLanguageTag("pt-BR")));
	}
	
	/*
	 * Retorna a String com a primeira letra de cada palavra em maiusculo.
	 * Exemplo: "the new york times" fica 'The New York Times"
	 */
	public static String capitalizeWords(String text) {
		return WordUtils.capitalizeFully(text.toLowerCase());
	}
	
	/*
	 * @param
	 * Mascara para Conta Corrente
	 */
	public static String mascaraContaCorrente(String conta) {		
		return  format(conta, 
					formatValue(conta.substring(0, conta.length()-1))
					.replace(",00", "-#")
					.replaceAll("[0-9]", "#"));
	}	
}
