package com.devandrade.financemanagemei.servico;

import com.devandrade.financemanagemei.dominio.Empresa;
import com.devandrade.financemanagemei.exception.DominioInvalidoException;
import com.devandrade.financemanagemei.exception.RelatorioException;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class GerenciadorArquivo {
    private static String gerarDataArquivo() {
        DateTimeFormatter formatador = DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm-ss");
        return LocalDateTime.now().format(formatador);
    }

    public static File salvarRelatorio(Empresa empresa) {
        if (empresa == null) {
            throw new DominioInvalidoException("Empresa Invalida");
        }

        File diretorioArquivoRelatorio = new File("relatorios");
        if (!diretorioArquivoRelatorio.exists()) {
            boolean isDiretorioCreated = diretorioArquivoRelatorio.mkdirs();
            if (!isDiretorioCreated) {
                throw new RelatorioException("Erro ao criar a pasta relatorios");
            }
        }

        String cnpjLimpo = empresa.getCnpjEmpresa().getCnpjLimpo();
        String dataRelatorio = gerarDataArquivo();
        File arquivoRelatorio = new File(diretorioArquivoRelatorio, "relatorio_" + cnpjLimpo + "_" + dataRelatorio + ".txt");

        try (FileWriter fw = new FileWriter(arquivoRelatorio, StandardCharsets.UTF_8); BufferedWriter bw = new BufferedWriter(fw)) {
            bw.write(empresa.toString());
        } catch (IOException e) {
            throw new RelatorioException("Erro ao gerar relatorio da empresa", e);
        }

        return arquivoRelatorio;
    }
}
