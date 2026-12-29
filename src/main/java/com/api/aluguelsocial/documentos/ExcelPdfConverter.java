package com.api.aluguelsocial.documentos;

import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.Locale;
import java.util.concurrent.TimeUnit;

@Component
public class ExcelPdfConverter {
    private static final String EXPORTAR = """
            $ErrorActionPreference = 'Stop'
            $excel = $null
            $book = $null
            $sheet = $null
            try {
                $excel = New-Object -ComObject Excel.Application
                $excel.Visible = $false
                $excel.DisplayAlerts = $false
                $book = $excel.Workbooks.Open($env:LISTA_XLSX, 0, $true)
                $sheet = $book.Worksheets.Item(1)
                $sheet.ExportAsFixedFormat(0, $env:LISTA_PDF, 0, $true, $false)
            } catch {
                [Console]::Error.WriteLine($_.Exception.Message)
                exit 1
            } finally {
                if ($null -ne $sheet) {
                    [void][Runtime.InteropServices.Marshal]::ReleaseComObject($sheet)
                }
                if ($null -ne $book) {
                    $book.Close($false)
                    [void][Runtime.InteropServices.Marshal]::ReleaseComObject($book)
                }
                if ($null -ne $excel) {
                    $excel.Quit()
                    [void][Runtime.InteropServices.Marshal]::ReleaseComObject($excel)
                }
            }
            """;

    public byte[] converter(byte[] xlsx) throws IOException {
        if (!System.getProperty("os.name").toLowerCase(Locale.ROOT).contains("windows")) {
            throw new IOException("A exportação da lista requer Windows com Microsoft Excel instalado.");
        }
        Path pasta = Files.createTempDirectory("lista-excel-");
        Process processo = null;
        try {
            Path entrada = pasta.resolve("lista.xlsx");
            Path saida = pasta.resolve("lista.pdf");
            Path log = pasta.resolve("excel.log");
            Files.write(entrada, xlsx);
            var comando = new ProcessBuilder("powershell.exe", "-NoProfile", "-NonInteractive", "-Command", EXPORTAR);
            comando.environment().put("LISTA_XLSX", entrada.toAbsolutePath().toString());
            comando.environment().put("LISTA_PDF", saida.toAbsolutePath().toString());
            comando.redirectErrorStream(true);
            comando.redirectOutput(log.toFile());
            processo = comando.start();
            if (!processo.waitFor(90, TimeUnit.SECONDS)) {
                throw new IOException("O Microsoft Excel excedeu o tempo de exportação da lista.");
            }
            if (processo.exitValue() != 0 || !Files.isRegularFile(saida)) {
                throw new IOException("Não foi possível exportar a lista com Microsoft Excel. " +
                        "Verifique se o Excel está instalado e configurado para este usuário. " + Files.readString(log));
            }
            return Files.readAllBytes(saida);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IOException("Exportação da lista interrompida.", e);
        } finally {
            if (processo != null && processo.isAlive()) processo.destroyForcibly();
            try (var arquivos = Files.walk(pasta)) {
                for (Path arquivo : arquivos.sorted(Comparator.reverseOrder()).toList()) {
                    Files.deleteIfExists(arquivo);
                }
            } catch (IOException ignored) {
                // O Windows pode manter o arquivo aberto brevemente após a exportação.
            }
        }
    }
}
