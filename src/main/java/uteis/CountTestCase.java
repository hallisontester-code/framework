package uteis;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.FileVisitResult;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.SimpleFileVisitor;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.function.Consumer;

import org.apache.commons.lang.StringUtils;
import org.json.simple.JSONObject;

import com.google.gson.Gson;

import exception.AutomacaoBusinessException;
import io.restassured.path.json.JsonPath;
import reporter.ReportListener;

public class CountTestCase {

	static String cenario = null;
	static int countCT, countGeneral = 0;
	static Set<String> list = new HashSet<>();
	
	/**
	 * Vasculha nos diretorios do projeto todos os datapools e contabiliza os casos de testes
	 */
	@SuppressWarnings("unchecked")
	public static JsonPath countTestCases() {
        Set<String> fileList = new HashSet<>();
        Map<String, Map<String, Set<String>>> funcionalidade = new TreeMap<>();
        List<String> resumo = new ArrayList<>();
        FileWriter fileWriter;
        try {
            FileUtil.delete("src/main/resources/Cobertura_Testes.txt");
            fileWriter = new FileWriter("src/main/resources/Cobertura_Testes.txt");
            Files.walkFileTree(Paths.get("src"), new SimpleFileVisitor<Path>() {
                @Override
                public FileVisitResult visitFile(Path file, BasicFileAttributes attrs)
                        throws IOException {
                    if (!Files.isDirectory(file) && !file.toString().contains("jsonSchema") && file.getFileName().toString().contains(".json")) {
                        fileList.add(file.toAbsolutePath().toString());
                    }
                    return FileVisitResult.CONTINUE;
                }
            });
        } catch (IOException e) {
            throw new AutomacaoBusinessException("Falha ao tentar ler arquivo datapool: ", e);
        }

        fileList.stream().sorted().iterator().forEachRemaining(dp -> {
            String name = "Funcionalidade: " + dp.split("\\\\")[dp.split("\\\\").length - 1].split("\\.")[0].replaceAll("[D-d]pt", "");
            countCT = 0;
            Map<String, Set<String>> mapa = new TreeMap<>();  // Utiliza TreeMap para ordenar as chaves

            try {
                Datapool dpFile = new Datapool(dp);
                dpFile.dpFull.get().forEach((Consumer<JSONObject>) cenario -> {
                    try {
                        countCT += StringUtils.countMatches(cenario.toString(), "\"CT\":");
                        if (StringUtils.countMatches(cenario.toString(), "\"CT\":") > 0) {
                            ReportListener.cenario.set(cenario.get("id").toString());
                            Set<String> list = new HashSet<>();
                            dpFile.getTestCasesToJsonPath().forEach(ct -> {
                                list.add(ct.getString("CT"));
                            });
                            try {
                                mapa.put(ReportListener.cenario.get() + " - " + cenario.get("Cenário").toString(), list);
                            } catch (Exception e) {
                                mapa.put(ReportListener.cenario.get(), list);
                            }
                        }
                    } catch (Exception e) {
                        Log.info("\tIGNORANDO CENARIO: " + cenario);
                    }
                });
            } catch (Exception ex) {
                Log.info("\tIGNORANDO ARQUIVO VAZIO: " + dp);
            }
            if (countCT > 0) {            	
					funcionalidade.put(name + " - " + countCT + " CT's", mapa); // Preserva a ordem do mapa
            }
            countGeneral += countCT;
            resumo.add(name + " | CTs: " + countCT);
            Log.info(name + " | CTs: " + countCT);
        });

        System.out.println("\n\tTOTAL GERAL DE CASOS DE TESTES: " + countGeneral);

        try (BufferedWriter writer = new BufferedWriter(fileWriter)) {
            writer.write("\n\tTOTAL GERAL DE CASOS DE TESTES: " + countGeneral + "\n\n");
            writer.write(JsonPath.from(new Gson().toJson(funcionalidade)).prettify());
            writer.write("\n\n============ = ARQUIVOS EM GERAL = ===============\n\n");
            for (String item : resumo) {
                writer.write(item);
                writer.newLine();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return JsonPath.from(new Gson().toJson(funcionalidade));
	}
}
