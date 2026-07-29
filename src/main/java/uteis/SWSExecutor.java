package uteis;

import java.util.Map;

import br.com.sicoob.sws.api.dominio.ServidorAplicacao;
import br.com.sicoob.sws.api.dominio.TipoParametro;
import br.com.sicoob.sws.emulador.executor.EmuladorSWS;
import br.com.sicoob.sws.emulador.io.Entrada;
import br.com.sicoob.sws.emulador.io.Entrada.Job;

public class SWSExecutor {

	/**Classe para interagir com SWS
	 */
	public static String executaJobSemParametro(String jobPath, String balanceador, String porta) {
		Job job = Entrada.proJobSequencial(jobPath);
		String resposta = "";

		try {
			Entrada entrada = Entrada.criarExecucao(job, Entrada.comParametro("", "", TipoParametro.TEXTO),
					Entrada.noServidor(balanceador, porta, ServidorAplicacao.WAS));
			EmuladorSWS emuladorSWS = new EmuladorSWS();
			emuladorSWS.comConsole().processar(entrada);

			int contador = 0;
			Boolean sucesso = true;
			while (!emuladorSWS.comConsole().isFinalizado()) {
				Log.info("Executando o job " + jobPath);
				if (contador >= 25) {
					resposta = "Job" + jobPath + " estourou o limite de tempo " + emuladorSWS.getSaidaSteps();
					sucesso = false;
					break;
				}
				Thread.sleep(1000);
				contador++;
			}

			if (sucesso)
				resposta = "Job " + jobPath +": " +emuladorSWS.getSaidaJob();

		} catch (Exception e) {
			resposta = "Erro no SWS... " + e.getStackTrace();
		}
		Log.info(resposta);
		return resposta;
	}
	
	/*
	 * exemplo map:
	 *	Map<String, Object> parametros = new HashMap<String, Object>();
	 *	parametros.put("chaveFluxo", "DescParametro");
	 *	parametros.put("valorFluxo", "1006;8;3688");
	 *	parametros.put("tipoFluxo", "TEXTO");
	 *	parametros.put("chave", "numCooperativa");
	 *	parametros.put("valor", 3133);
	 *	parametros.put("tipo", "INTEIRO");
	 */
	public static String executaJobComParametro(String jobPath,  Map<String,Object> parametros,String balanceador, String porta) {
		Job job = Entrada.proJobSequencial(jobPath);
		String resposta = "";

		try {
			br.com.sicoob.sws.emulador.io.Entrada.Parametro p = br.com.sicoob.sws.emulador.io.Entrada.parametro(
					parametros.get("chaveFluxo").toString(), 
					parametros.get("valorFluxo"),
					TipoParametro.valueOf(parametros.get("tipoFluxo").toString()));
			Entrada entrada = Entrada
					.criarExecucao(job,
							Entrada.comParametro(parametros.get("chave").toString(), 
									parametros.get("valor").toString(),
									TipoParametro.valueOf(parametros.get("tipo").toString())),
							Entrada.noServidor(balanceador, porta, ServidorAplicacao.WAS))
					.comParametrosDoFluxo(p);
			
			EmuladorSWS emuladorSWS = new EmuladorSWS();
			emuladorSWS.comConsole().processar(entrada);

			int contador = 0;
			Boolean sucesso = true;
			while (!emuladorSWS.comConsole().isFinalizado()) {
				Log.info("Executando o job " + jobPath);
				if (contador >= 60) {
					resposta = "Job" + jobPath + " estourou o limite de tempo " + emuladorSWS.getSaidaSteps();
					sucesso = false;
					break;
				}
				Thread.sleep(1000);
				contador++;
			}

			if (sucesso)
				resposta = "Job " + jobPath +": " +emuladorSWS.getSaidaJob();

		} catch (Exception e) {
			resposta = "Erro no SWS... " + e.getStackTrace();
		}
		Log.info(resposta);
		return resposta;
	}
	
	public static String executaJobSemParametro(String jobPath,Map<String,Object>parametrosEntrada, String balanceador, String porta) {
		Job job = Entrada.proJobSequencial(jobPath);
		String resposta = "";

		try {
			Entrada entrada = Entrada.criarExecucao(job, Entrada.comParametro(parametrosEntrada.get("chave").toString(), parametrosEntrada.get("valor"), TipoParametro.valueOf(parametrosEntrada.get("tipo").toString())),
					Entrada.noServidor(balanceador, porta, ServidorAplicacao.WAS));
			EmuladorSWS emuladorSWS = new EmuladorSWS();
			emuladorSWS.comConsole().processar(entrada);

			int contador = 0;
			Boolean sucesso = true;
			while (!emuladorSWS.comConsole().isFinalizado()) {
				Log.info("Executando o job " + jobPath);
				if (contador >= 25) {
					resposta = "Job" + jobPath + " estourou o limite de tempo " + emuladorSWS.getSaidaSteps();
					sucesso = false;
					break;
				}
				Thread.sleep(1000);
				contador++;
			}

			if (sucesso)
				resposta = "Job " + jobPath +": " +emuladorSWS.getSaidaJob();

		} catch (Exception e) {
			resposta = "Erro no SWS... " + e.getStackTrace();
		}
		Log.info(resposta);
		return resposta;
	}
}
