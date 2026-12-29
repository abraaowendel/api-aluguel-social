package com.api.aluguelsocial.documentos;

import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.concurrent.TimeUnit;

@Component
public class WordPdfConverter {
    // O Word exporta o próprio DOCX, preservando sua paginação e formatação.
    private static final String EXPORTAR = """
            $ErrorActionPreference = 'Stop'
            $word = $null
            $doc = $null
            try {
                $word = New-Object -ComObject Word.Application
                $word.Visible = $false
                $word.DisplayAlerts = 0
                $doc = $word.Documents.Open($env:RECIBO_DOCX, $false, $true)
                $doc.ExportAsFixedFormat($env:RECIBO_PDF, 17)
            } catch {
                [Console]::Error.WriteLine($_.Exception.Message)
                exit 1
            } finally {
                if ($null -ne $doc) {
                    $doc.Close(0)
                    [void][Runtime.InteropServices.Marshal]::ReleaseComObject($doc)
                }
                if ($null -ne $word) {
                    $word.Quit()
                    [void][Runtime.InteropServices.Marshal]::ReleaseComObject($word)
                }
            }
            """;

    public byte[] converter(byte[] docx) throws IOException {
        if (!System.getProperty("os.name").toLowerCase(java.util.Locale.ROOT).contains("windows")) {
            throw new IOException("A exportação fiel dos recibos requer Windows com Microsoft Word instalado.");
        }
        Path pasta = Files.createTempDirectory("recibo-word-");
        Process processo = null;
        try {
            Path entrada = pasta.resolve("recibos.docx");
            Path saida = pasta.resolve("recibos.pdf");
            Path log = pasta.resolve("word.log");
            Files.write(entrada, docx);
            var comando = new ProcessBuilder("powershell.exe", "-NoProfile", "-NonInteractive", "-Command", EXPORTAR);
            comando.environment().put("RECIBO_DOCX", entrada.toAbsolutePath().toString());
            comando.environment().put("RECIBO_PDF", saida.toAbsolutePath().toString());
            comando.redirectErrorStream(true);
            comando.redirectOutput(log.toFile());
            processo = comando.start();
            if (!processo.waitFor(90, TimeUnit.SECONDS)) {
                throw new IOException("O Microsoft Word excedeu o tempo de exportação do recibo.");
            }
            if (processo.exitValue() != 0 || !Files.isRegularFile(saida)) {
                throw new IOException("Não foi possível exportar o recibo com Microsoft Word. " +
                        "Verifique se o Word está instalado e configurado para este usuário. " + Files.readString(log));
            }
            return Files.readAllBytes(saida);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IOException("Exportação do recibo interrompida.", e);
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
