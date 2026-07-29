package uteis;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

import org.apache.poi.hssf.usermodel.HSSFCell;
import org.apache.poi.hssf.usermodel.HSSFRow;
import org.apache.poi.hssf.usermodel.HSSFSheet;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;


public class ManipuladorXLS {

	//Configura o numero de linhas e colunas para serem lidas
	private static int MAX_COLUNAS_PLAN = 0;
	private static int MAX_LINHAS_PLAN = 0;

	private String workbookName = null;
	private InputStream inp = null;
	private Workbook wb = null;
	Sheet sheet = null;
	FileOutputStream fileOut = null;
	
	/**Classe manipuladora de arquivos XLS
	 */
	public ManipuladorXLS(String pathDaPlanilha, int numeroDeLinhas, int numeroDeColunas) {
		MAX_LINHAS_PLAN = numeroDeLinhas;
		MAX_COLUNAS_PLAN = numeroDeColunas;
		this.workbookName = pathDaPlanilha;
	}

	/**
	 * Retorna matriz de dados da planilha conforme numero de linhas e colunas passada.
	 * 
	 * @return Object [numerodelinhas]x[numerodecolunas]
	 */
	public Object[][] getMatrizDados() {

		Object[][] obj = new Object[MAX_LINHAS_PLAN][MAX_COLUNAS_PLAN];

		//faz a leitura da planilha conforme o numero de linha passada
		for(int i=0;i < MAX_LINHAS_PLAN; i++){
			obj[i] = this.lerLinhaPlanilha2(i+1);
		}		
		return obj;
	}

	/**********************************************************************
	 * Ler os dados de uma planilha Excel,<p>
	 * 
	 * Exemplo: Conteudo = LerPlanilha("C:\\teste.xls", 2, 4);
	 */
	public String lerDadosPlanilha(int linha, int coluna) {
		String caminho = workbookName;
		if(workbookName!= null){
			File fp = new File(caminho);
			try {

				jxl.Workbook wb = jxl.Workbook.getWorkbook(fp);
				jxl.Sheet aba = wb.getSheet(0);
				return aba.getCell(coluna - 1, linha - 1).getContents().toString();

			} catch (Exception ioe) {
				new RuntimeException();
				return null;
			}
		}else{
			System.out.println("\n\n ==> Caminho do arquivo da massa de teste indefinido.\n\n");
			return null;
		}
	}
	/**********************************************************************
	 * Ler os dados de uma planilha Excel,<p>
	 * 
	 * Exemplo: Conteudo = LerPlanilha("C:\\teste.xls", 2, 4);
	 */
	public List<String> lerLinhaPlanilha(int numerolinha) {
		String caminho = workbookName;
		List<String>  linha = new ArrayList<String>();
		if(workbookName!= null){
			File fp = new File(caminho);
			try {
				jxl.Workbook wb = jxl.Workbook.getWorkbook(fp);
				jxl.Sheet aba = wb.getSheet(0);

				//varre a linha da planilha (maximo 200 colunas)
				for( int i=1; i < MAX_COLUNAS_PLAN; i++){
					String celula = aba.getCell(i - 1, numerolinha - 1).getContents().toString();
					if(celula != ""){
						linha.add(celula);
					}
				}

				return linha;

			} catch (Exception ioe) {
				ioe.printStackTrace();
				return null;
			}
		}else{
			System.out.println("\n\n ==> Caminho do arquivo da massa de teste indefinido.\n\n");
			return null;
		}
	}
	/**********************************************************************
	 * Ler os dados de uma planilha Excel,<p>
	 * 
	 * Exemplo: Conteudo = LerPlanilha("C:\\teste.xls", 2, 4);
	 */
	public String[] lerLinhaPlanilha2(int numerolinha) {
		String caminho = workbookName;
		String[] linha = new String[MAX_COLUNAS_PLAN];
		if(workbookName!= null){
			File fp = new File(caminho);
			try {
				jxl.Workbook wb = jxl.Workbook.getWorkbook(fp);
				@SuppressWarnings("unused")
				jxl.Sheet aba = wb.getSheet(0);

				//varre a linha da planilha (maximo 200 colunas)
				for( int i=1; i <= MAX_COLUNAS_PLAN; i++){
					//String celula = aba.getCell(i-1, numerolinha - 1).getContents().toString();
					String celula = getCellValue("Plan1", numerolinha, i);
					if(celula != ""){
						linha[i-1] = celula;
					}
				}

				return linha;

			} catch (Exception ioe) {
				ioe.printStackTrace();
				return linha;
			}
		}else{
			System.out.println("\n\n ==> Caminho do arquivo da massa de teste indefinido.\n\n");
			return null;
		}
	}

	/**********************************************************************
	 * Manterdadosplanilha(Param1, Param2, Param3, Param4, Param5): inclui dados
	 * em uma planilha. Onde: Param1 = Caminho + Nome da Planilha Param2 = Nome
	 * da Aba Param3 = Linha Param4 = Coluna Param5 = Conteudo
	 */
	public void manterdadosPlanilha(String aba, int linha, int coluna,
			String conteudo) {
		if(workbookName != null){
			conteudo = "" + conteudo;
			try {
				coluna = coluna - 1;
				linha = linha - 1;
				HSSFWorkbook livro = new HSSFWorkbook(new FileInputStream(workbookName));
				HSSFSheet folha = livro.getSheetAt(0);
				HSSFRow linhaFolha = folha.getRow(linha);
				HSSFCell celula = linhaFolha.createCell((short) coluna);
				celula.setCellValue(conteudo);
				FileOutputStream stream = new FileOutputStream(workbookName);
				livro.write(stream);
				stream.flush();
				stream.close();
			} catch (IOException e) {
				e.printStackTrace();
			}
		}else{
			System.out.println("\n\n ==> Caminho do arquivo da massa de teste indefinido.\n\n");
		}
	}
	/**
	 * Get Value of an individual Cell by passing it's reference value
	 * 
	 * @param sheetName
	 *            , cellReference
	 * 
	 **/
	public String getCellValue(String sheetName, String cellReference) {
		int cl;
		int ro = 0;
		cl = cellReference.charAt(0) - 65;
		ro = Integer.parseInt(cellReference.substring(1));
		ro = ro - 1;

		// Initialize necessary variables..
		getInstance(sheetName);

		Row row = sheet.getRow(ro);
		Cell cell = row.getCell(cl);

		try {
			inp.close();
		} catch (IOException e) {
			e.printStackTrace();
		}

		return cell.toString();
	}

	/**
	 * Get Value of an individual Cell by passing it's reference value
	 * 
	 * @param sheetName
	 *            , rowNum, columnNum
	 * 
	 **/
	public String getCellValue(String sheetName, int rowNum, int columnNum) {
		int cl;
		int ro = 0;
		cl = columnNum - 1;
		ro = rowNum;
		ro = ro - 1;

		// Initialize necessary variables..
		getInstance(sheetName);

		Row row = sheet.getRow(ro);
		Cell cell = row.getCell(cl);

		try {
			inp.close();
		} catch (IOException e) {
			e.printStackTrace();
		}

		return cell.toString();
	}

	/**
	 * Returns a String array when provided with row number and start column
	 * Name
	 * 
	 * @param sheetName
	 *            , rowNum, startColumn
	 * 
	 **/
	public String[] getRow(String sheetName, int rowNum, String startColumn,
			String EndColumn) {

		int clStart, clEnd;
		clStart = startColumn.charAt(0) - 65;
		clEnd = EndColumn.charAt(0) - 65;

		// Initialize necessary variables..
		getInstance(sheetName);

		Row row = sheet.getRow(rowNum - 1);
		String[] returnString = new String[clEnd - clStart + 1];

		for (int i = 0; i < returnString.length; i++) {
			Cell cell = row.getCell(clStart + i);
			returnString[i] = cell.toString();
		}

		try {
			inp.close();
		} catch (IOException e) {
			e.printStackTrace();
		}

		return returnString;
	}

	/**
	 * Returns a String array when provided with column Name, start row and end
	 * row
	 * 
	 * @param sheetName
	 *            , columnName, startRow, lastRow
	 * 
	 **/
	public String[] getColumn(String sheetName, String columnName,
			int startRow, int lastRow) {
		int cl = columnName.charAt(0) - 65;

		// Initialize necessary variables..
		getInstance(sheetName);

		String[] returnString = new String[lastRow - startRow + 1];

		for (int i = 0; i < returnString.length; i++) {
			Row row = sheet.getRow(startRow - 1 + i);
			Cell cell = row.getCell(cl);
			returnString[i] = cell.toString();
		}

		try {
			inp.close();
		} catch (IOException e) {
			e.printStackTrace();
		}

		return returnString;
	}

	/**
	 * Updates a cellvalue of the provided reference with given value
	 * 
	 * @param sheetName
	 *            , cellReference, cellValue
	 * 
	 **/
	public void updateCell(String sheetName, String cellReference,
			String cellValue) {
		int cl;
		int ro = 0;
		cl = cellReference.charAt(0) - 65;
		ro = Integer.parseInt(cellReference.substring(1));
		ro = ro - 1;

		// Initialize necessary variables..
		getInstance(sheetName);

		Row row = sheet.getRow(ro);
		Cell cell = row.getCell(cl);
		if (cell == null)
			cell = row.createCell(3);
		cell.setCellValue(cellValue);

		// Cleanup
		writeNClose();
	}

	/**
	 * Updates entire row as per the array input
	 * 
	 * @param sheetName
	 *            , rowNum, startColumn, rowValues
	 * 
	 **/
	public void updateRow(String sheetName, int rowNum, String startColumn,
			String[] rowValues) {

		// Initialize necessary variables..
		getInstance(sheetName);

		Row row = sheet.getRow(rowNum - 1);
		int cl;
		cl = startColumn.charAt(0) - 64;
		cl = cl - 1;

		for (int i = 0; i < rowValues.length; i++) {
			Cell cell = row.getCell(cl + i);
			if (cell == null)
				cell = row.createCell(cl + i);
			cell.setCellValue(rowValues[i]);
		}

		// Cleanup
		writeNClose();
	}

	/**
	 * Updates entire column as per the array input
	 * 
	 * @param sheetName
	 *            , rowNum, coloumnName, startRow, columnValues
	 * 
	 **/
	public void updateColumn(String sheetName, String coloumnName,
			int startRow, String[] columnValues) {

		// Initialize necessary variables..
		getInstance(sheetName);

		int cl;
		cl = coloumnName.charAt(0) - 64;
		cl = cl - 1;

		for (int i = 0; i < columnValues.length; i++) {
			Row row = sheet.getRow(startRow - 1 + i);
			Cell cell = row.getCell(cl);
			if (cell == null)
				cell = row.createCell(cl);
			cell.setCellValue(columnValues[i]);
		}

		// Cleanup
		writeNClose();
	}

	/**
	 * Creates excel file as per the inputs
	 * 
	 * @param fileName
	 * 
	 **/


	public void getInstance(String sheetName){
		try {
			inp = new FileInputStream(workbookName);
			wb.createSheet(inp.toString());
		} catch (Exception e) {
			e.printStackTrace();
		}
		sheet = wb.getSheet(sheetName);
	}

	private void writeNClose() {

		// Write the output to a file
		try {
			fileOut = new FileOutputStream(workbookName);
		} catch (FileNotFoundException e) {
			e.printStackTrace();
		}
		try {
			wb.write(fileOut);
		} catch (IOException e) {
			e.printStackTrace();
		}
		try {
			fileOut.close();
		} catch (IOException e) {
			e.printStackTrace();
		}
	}
}


