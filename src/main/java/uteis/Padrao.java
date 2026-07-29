package uteis;

import java.util.regex.Pattern;

/**
 * Patterns
 * */
public enum Padrao {    
	
    VALOR_MONETARIO("^(-?R\\$)? -??\\d{1,3}(\\.\\d{3})*(,\\d{2})?[ ]?[C|D]?$"),
    DATA("^(0[1-9]|[12][0-9]|3[01])[/.]?(0[1-9]|1[012])([/.]?[12][0-9]+)?( ([01]?[0-9]|2[0-3])([:.]?[0-5][0-9])?([:.]?[0-5][0-9])?([ ]?[a|p]m)?)?$"),
    HORA("^([01]?[0-9]|2[0-3]):[0-5][0-9](:[0-5][0-9])?$"),
    UF("^([A-Z]{2}$)"),
    CEP("[0-9]{2}.[0-9]{3}-[0-9]{3}"),
    TELEFONE("^(\\(\\d{2}\\)?\\s?|\\d{2}(\\-|\\s))?\\d{2,4}(\\-|\\s)?\\d{4,5}$"),
    CELULAR("^\\([1-9]{2}\\) ?[2-9][0-9]{3,4}\\-?[0-9]{4}$"),
    EMAIL("^([a-zA-Z0-9_\\-\\.]+)@((\\[[0-9]{1,3}\\.[0-9]{1,3}\\.[0-9]{1,3}\\.)|(([a-zA-Z0-9\\-]+\\.)+))([a-zA-Z]{2,4}|[0-9]{1,3})(\\]?)$"),
    NUMERICO("^\\d+$"),
    ALFABETICO("[a-zA-Z_0-9]"),
    COD_SEGURANCA("[0-9]{5}"),
    VALOR_MONETARIO_3DEC("^(-?R\\$)? -??\\d{1,3}(\\.\\d{3})*(,\\d{3})?[ ]?[C|D]?$"),
    VALOR_MONETARIO_13DEC("^(-?R\\$)? -??\\d{1,3}(\\.\\d{3})*(,\\d{13})?[ ]?[C|D]?$"),
    MATRICULA("[0-9]{6}"),
	CPF("^\\d{3}\\.\\d{3}\\.\\d{3}-\\d{2}$"),
	CNPJ("^\\d{2}\\.\\d{3}\\.\\d{3}/\\d{4}-\\d{2}$"),
	PROCESSO("^\\d{12}-\\d{3}$"),
	APENAS_LETRAS_MINUSCULAS("^[a-z]+$"),
    APENAS_LETRAS_MAIUSCULAS("^[A-Z]+$"),
    SE_CONTEM_APENAS_ESPACOS_EM_BRANCO("^[\\w.-]+@[\\w.-]+\\.[a-zA-Z]{2,}$"),
    DATA_FORMATO_PADRAO_BR("^(0?[1-9]|[12][0-9]|3[01])/(0?[1-9]|1[0-2])/((19|20)\\d{2})$"),
    DATA_HORA_FORMATO_PADRAO_BR("^([1-9]|([012][0-9])|(3[01]))/([0]{0,1}[1-9]|1[012])/\\d\\d\\d\\d (20|21|22|23|[0-1]?\\d):[0-5]?\\d:[0-5]?\\d$"),
    VALOR_DECIMAL_PADRAO_BR("^\\d{1,3}(\\.\\d{3})*(,\\d{2})?$"),
    VALOR_DECIMAL_8CASAS_BR("^\\d{1,8}(\\.\\d{3})*(,\\d{8})?$"),
    VALOR_MONETARIO_PADRAO_BR_COM_CIFRAO("^R\\$\\s?\\d{1,3}(\\.\\d{3})*(,\\d{2})?$"),
    VALOR_COM_PERCENTUAL("^\\d{1,3}(\\.\\d{3})*,\\d{2}%\\s?$"),
    CONTA_CORRENTE("^\\d{1,3}(?:\\.\\d{3})*-\\d$"),
    HEXADECIMAL("^[0-9A-Fa-f]+$"),
    UDID("^[0-9A-Fa-f]{40}$");
    
    private final String regex;
    
    Padrao(String padrao){
        regex = padrao;
    }
    
    public Pattern getRegex(){
    	return Pattern.compile(regex);
    }
    
    public Pattern compileRegex(String regex) {
    	return Pattern.compile(regex);
    }   

}
