/*
package pe.edu.pucp.eventia.util;

import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Row;

import java.io.FileOutputStream;

public class ExportadorExcel {
    private String nombreArchivo;
    private XSSFWorkbook workbook;
    private Sheet hojaActual;

    public ExportadorExcel(String nombreArchivo) {
        this.nombreArchivo = nombreArchivo;
    }

    public void crearLibro() {
        this.workbook = new XSSFWorkbook();
    }

    public void crearHoja(String nombre) {
        if (this.workbook != null) {
            this.hojaActual = this.workbook.createSheet(nombre);
        }
    }

    public void escribirEncabezados(String[] columnas) {
        if (this.hojaActual != null) {
            Row fila = this.hojaActual.createRow(0);
            for (int i = 0; i < columnas.length; i++) {
                fila.createCell(i).setCellValue(columnas[i]);
            }
        }
    }

    public void escribirFila(Object[] datos) {
        if (this.hojaActual != null) {
            int rowNum = this.hojaActual.getLastRowNum() + 1;
            Row fila = this.hojaActual.createRow(rowNum);
            for (int i = 0; i < datos.length; i++) {
                if (datos[i] != null) {
                    fila.createCell(i).setCellValue(datos[i].toString());
                } else {
                    fila.createCell(i).setCellValue("");
                }
            }
        }
    }

    public void guardarArchivo(String ruta) {
        try (FileOutputStream fileOut = new FileOutputStream(ruta)) {
            if (this.workbook != null) {
                this.workbook.write(fileOut);
                this.workbook.close();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
*/
