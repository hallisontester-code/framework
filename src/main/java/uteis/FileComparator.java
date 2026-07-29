package uteis;

import java.util.List;

public class FileComparator {

	public FileComparator() {
		// TODO Auto-generated constructor stub
	}
	
	public static void compare(String file1, String file2) {
		List<String> list1 = FileUtil.getContent(file1),
					 list2 = FileUtil.getContent(file2);
		String result = FileUtil.create("Result_ComparatorFiles_" + DateUtilities.getDataAtual("ddMMyyyy_hhmmss_SSS") + ".txt", true).toString();
		
		StringBuffer validator = new StringBuffer(), 
				resultArq2 = new StringBuffer(), 
				resultArq1 = new StringBuffer();
		
		validator.append("LINHAS EM COMUM ENTRE OS 2 ARQUIVOS\n");
		resultArq2.append("\n\nLINHAS DO ARQUIVO 2 - DIVERGENTES\n");
		resultArq1.append("\n\nLINHAS DO ARQUIVO 1 - DIVERGENTES\n");
		
		list2.forEach(line -> {
			if(list1.contains(line)){
				validator.append(line + "\n");
			}else {
				resultArq2.append(line + "\n");
			}
		});
		
		list1.forEach(line -> {
			if(!list2.contains(line)){
				resultArq1.append(line + "\n");
			}
		});
		
		FileUtil.setContent(result, validator.toString() + resultArq1 + resultArq2);		
	}
}
