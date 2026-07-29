package estruturas;

import java.util.ArrayList;

import uteis.DateUtilities;

public class Builder {
	/**
	 * Classe para fabricar novas particoes
	 *
	 */
	public ArrayList<Model> obtemEstrutura(String nomeClasse){
		ArrayList<Model> lista = new ArrayList<Model>();
		try {
			AbstractEstrutura est = (AbstractEstrutura)Class.forName(nomeClasse).getDeclaredConstructor().newInstance();
			lista = est.getVal();
		} catch (Exception e) {
			e.printStackTrace();
		}
		return lista;
	}
	
	public String builder(ArrayList<String> lista, ArrayList<Model> estr){
		StringBuffer particao = new StringBuffer();

		for (int i = 0; i < lista.size(); i++) {
			int tamanho = estr.get(i).getValor(),
			diferenca = tamanho - lista.get(i).length();
			String tipo = estr.get(i).getDom().toString();
//			System.out.println(lista.get(i));
			
			if(tipo.equalsIgnoreCase("Numeric")){
				for (int j = 0; j < diferenca; j++) {
					particao.append("0");					
				}
				particao.append(lista.get(i));
			}else if(tipo.equalsIgnoreCase("Alfanumeric")){
				particao.append(lista.get(i));
				for (int j = 0; j < diferenca; j++) {
					particao.append(" ");					
				}
			}else if(tipo.equalsIgnoreCase("Data")){
				particao.append(DateUtilities.getDataAtual("yyyyMMdd"));

			}else{
				for (int j = 0; j < diferenca; j++) {
					particao.append("0");					
				}
				particao.append(lista.get(i));
			}
		}
		return particao.toString();
	}
	
	public String builder(ArrayList<String> lista, ArrayList<Model> estr, String novaData){
		StringBuffer particao = new StringBuffer();

		for (int i = 0; i < lista.size(); i++) {
			int tamanho = estr.get(i).getValor(),
			diferenca = tamanho - lista.get(i).length();
			String tipo = estr.get(i).getDom().toString();
//			System.out.println(lista.get(i));
			
			if(tipo.equalsIgnoreCase("Numeric")){
				for (int j = 0; j < diferenca; j++) {
					particao.append("0");					
				}
				particao.append(lista.get(i));
			}else if(tipo.equalsIgnoreCase("Alfanumeric")){
				particao.append(lista.get(i));
				for (int j = 0; j < diferenca; j++) {
					particao.append(" ");					
				}
			}else if(tipo.equalsIgnoreCase("Data")){
				particao.append(novaData);

			}else{
				for (int j = 0; j < diferenca; j++) {
					particao.append("0");					
				}
				particao.append(lista.get(i));
			}
		}
		return particao.toString();
	}
}
