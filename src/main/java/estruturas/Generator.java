package estruturas;

import java.util.ArrayList;
/**
 * Classe para remontar as estruturas manipuladas
 *
 */
public class Generator {
	public ArrayList<String> manipulaParticao(ArrayList<String> result, ArrayList<Model> estrutura, String campo, String valor){
		ArrayList<String> resultModificado = new ArrayList<String>();
		resultModificado =  result;

		for (int i = 0; i < estrutura.size(); i++) {
			if(estrutura.get(i).getNome().equalsIgnoreCase(campo)){
				if(estrutura.get(i).getValor()< valor.length()){
					valor = valor.substring(0, estrutura.get(i).getValor());
				}
				resultModificado.remove(i);
				resultModificado.add(i, valor);
			}
		}				
		return resultModificado; 
	}
}
