package estruturas;

import java.util.ArrayList;

public class Breaker {
	private String particaoCorrigida = "";
	/**
	 * Classe para quebrar as particoes com base em um modelo de estrutura
	 *
	 */
	public ArrayList<String> breaker(String particao, ArrayList<Model> modelo){
		ArrayList<String> part = new ArrayList<String>();
		int medTemp = 0,
		tamanho = 0;
		corrigeParticao(particao, modelo);
		
		try{	
			for (int i = 0; i < modelo.size(); i++) {
				tamanho = modelo.get(i).getValor();

				if(modelo.get(i).getDom().toString().equals("Numeric")){
					part.add(String.valueOf(particaoCorrigida.substring(medTemp, medTemp + tamanho)).replaceAll("\\D", ""));
				}else{
					part.add(particaoCorrigida.substring(medTemp, medTemp + tamanho));
				}
				medTemp += tamanho;
//				System.out.println(modelo.get(i).getNome() + ": " + part.get(i));
			} 
		}catch(Exception e){	
			System.out.println("PARTICAO INVALIDA");
			e.printStackTrace();		
		}
		return part;
	}
	
	public void corrigeParticao(String particao, ArrayList<Model> modelo){
		int total = 0;
		particaoCorrigida = particao; 
		
		for (int i = 0; i < modelo.size(); i++) {
			total+= modelo.get(i).getValor();
		}
		
		while(particaoCorrigida.length() < total){
			particaoCorrigida += " ";			
		}
		
		if(particaoCorrigida.length() > total){
			particaoCorrigida = particaoCorrigida.substring(0,total);
		}
	}
}
