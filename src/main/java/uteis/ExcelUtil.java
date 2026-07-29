package uteis;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.util.Locale;

import exception.AutomacaoBusinessException;
import jxl.Cell;
import jxl.Sheet;
import jxl.Workbook;
import jxl.WorkbookSettings;

public class ExcelUtil {

	/**
	 * Converte arquivos XLS para CSV
	 * @param arquivo
	 * @param tipo
	 * @param Delimiter
	 * @throws Exception
	 */
	public static void converte (String arquivo, String Delimiter){
		try {
			File origem = new File(FileUtil.getAbsolutePath(arquivo).toString());
			File destino = new File(FileUtil.getAbsolutePath(arquivo).toString().replace("xls", "csv"));
			OutputStream os = (OutputStream)new FileOutputStream(destino);
			String encoding = "WINDOWS-1251";
			OutputStreamWriter osw = new OutputStreamWriter(os, encoding);
			BufferedWriter bw = new BufferedWriter(osw);
			WorkbookSettings ws = new WorkbookSettings();
			ws.setLocale(Locale.forLanguageTag("pt-BR"));
			Workbook w = Workbook.getWorkbook(origem,ws);
			for (int sheet = 0; sheet < w.getNumberOfSheets(); sheet++){
				Sheet s = w.getSheet(sheet);
				bw.write(s.getName());
				bw.newLine();
				Cell[] row = null;					
				for (int i = 0 ; i < s.getRows() ; i++){
					row = s.getRow(i);
					if (row.length > 0){
						bw.write(row[0].getContents());
						for (int j = 1; j < row.length; j++){
							bw.write(Delimiter);
							String repl = row[j].getContents().replace(";",",");
							repl = repl.replace("\n","").replace("\r","");
							bw.write(repl);
						}
					}
					bw.newLine();
				}
			}
			bw.flush();
			bw.close();
			origem.delete();
		} catch (Exception e){
			throw new AutomacaoBusinessException("Falha ao converter o arquivo", e);

		}
	}
}
