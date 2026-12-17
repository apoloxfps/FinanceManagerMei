package com.devandrade.financemanagemei.main;

import com.devandrade.financemanagemei.dominio.*;
import com.devandrade.financemanagemei.exception.DominioInvalidoException;
import com.devandrade.financemanagemei.exception.RelatorioException;
import com.devandrade.financemanagemei.servico.ServicoContabilidade;
import com.devandrade.financemanagemei.servico.GerenciadorArquivo;
import com.devandrade.financemanagemei.util.StringUtil;

import java.io.File;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        while (true) {
            int opcao;
            try {
                System.out.println("=== Finance Manager Mei ===\n[ 1 ] Cadastrar Empresa MEI\n[ 2 ] Cadastrar MicroEmpresa (ME)\n[ 3 ] Sair do Sistema\nDigite 1, 2 ou 3");
                opcao = Integer.parseInt(scanner.nextLine());
                validarOpcao(opcao);
            } catch (NumberFormatException e) {
                System.out.println("Opção Informada não é numérico");
                continue;
            } catch (IllegalArgumentException e) {
                System.out.println("Erro: " + e.getMessage());
                continue;
            }

            if (opcao == 3) {
                System.out.printf("Total de Empresas MEI cadastradas nesta sessão: %d%n", EmpresaMei.getTotalDeEmpresasCadastradas());
                System.out.printf("Total de Micro Empresa (ME) cadastradas nesta sessão: %d%n", MicroEmpresa.getTotalDeEmpresasCadastradas());
                System.out.println("Sistema Finalizado.");
                break;
            }

            String razaoSocial;
            while (true) {
                try {
                    System.out.println("Razão Social (ex: nome completo ou nome da empresa/ME): ");
                    razaoSocial = scanner.nextLine();
                    Empresa.validarRazaoSocial(razaoSocial);
                    break;
                } catch (DominioInvalidoException e) {
                    System.out.println("Houve um erro: " + e.getMessage());
                }
            }

            Endereco endereco;
            while (true) {
                try {
                    System.out.print("Logradouro da Empresa: ");
                    String logradouro = scanner.nextLine();

                    System.out.print("Número da Empresa: ");
                    int numeroEmpresa = Integer.parseInt(scanner.nextLine());

                    System.out.print("Cidade da Empresa: ");
                    String cidadeEmpresa = scanner.nextLine();

                    System.out.print("Bairro da Empresa: ");
                    String bairroEmpresa = scanner.nextLine();

                    endereco = new Endereco(logradouro, numeroEmpresa, cidadeEmpresa, bairroEmpresa);
                    break;
                } catch (DominioInvalidoException e) {
                    System.out.println("Endereço Invalido -> " + e.getMessage());
                } catch (NumberFormatException e) {
                    System.out.println("Número do endereço precisa ser numérico");
                }
            }

            LocalDate dataAberturaEmpresa;
            while (true) {
                try {
                    System.out.println("Data de abertura da Empresa, ex 13/03/2003: ");
                    String dataInformada = scanner.nextLine();
                    dataAberturaEmpresa = Empresa.verificarDataAbertura(dataInformada);
                    break;
                } catch (DominioInvalidoException e) {
                    System.out.println(e.getMessage());
                } catch (DateTimeParseException e) {
                    System.out.println("Data Inválida, certifique-se de digitar uma data real no formato dd/mm/aaaa");
                }
            }

            Cnpj cnpj;
            while (true) {
                try {
                    System.out.println("CNPJ (ex: 12.345.678/0001-95): ");
                    String cnpjInformado = scanner.nextLine();
                    cnpj = new Cnpj(cnpjInformado);
                    break;
                } catch (DominioInvalidoException e) {
                    System.out.println(e.getMessage());
                }
            }

            Empresa empresaCadastrada;
            if (opcao == 2) {
                empresaCadastrada = new MicroEmpresa(razaoSocial, endereco, dataAberturaEmpresa, cnpj);
            } else {
                EmpresaMei empresaMei;
                while (true) {
                    try {
                        System.out.println("Nome Empresario: ");
                        String nomeEmpresario = scanner.nextLine();

                        System.out.println("Tipo de Atuação\n[ 1 ] Comercio \n[ 2 ] Industria \n[ 3 ] Prestação de Serviços\nDigite 1, 2 ou 3: ");
                        int tipoAtuacao = Integer.parseInt(scanner.nextLine());

                        TipoAtuacao atuacao = TipoAtuacao.fromCodigo(tipoAtuacao);
                        empresaMei = new EmpresaMei(nomeEmpresario, razaoSocial, atuacao, endereco, dataAberturaEmpresa, cnpj);
                        break;
                    } catch (DominioInvalidoException e) {
                        System.out.println("Houve um erro: " + e.getMessage());
                    } catch (NumberFormatException e) {
                        System.out.println("Valor precisa ser numérico");
                    }
                }

                while (true) {
                    System.out.println("Possui Funcionário?: Digite S ou N");
                    String respostaFuncionario = scanner.nextLine();
                    if (respostaFuncionario.equalsIgnoreCase("S") || respostaFuncionario.equalsIgnoreCase("SIM")) {
                        empresaMei.setPossuiFuncionario(true);
                        break;
                    } else if (respostaFuncionario.equalsIgnoreCase("N") || respostaFuncionario.equalsIgnoreCase("NAO") || respostaFuncionario.equalsIgnoreCase("NÃO")) {
                        empresaMei.setPossuiFuncionario(false);
                        break;
                    }
                    System.out.println("Resposta Invalida.");
                }
                empresaCadastrada = empresaMei;
            }

            Double[] faturamentosArray = new Double[12];
            for (int i = 0; i < faturamentosArray.length; i++) {
                try {
                    System.out.printf("Digite Seu Faturamento do Mês %d: ", (i + 1));
                    String entrada = scanner.nextLine();
                    if (entrada.trim().isEmpty()) {
                        faturamentosArray[i] = null;
                        continue;
                    }
                    String faturamentoMensalFormat = StringUtil.formatFaturamento(entrada);
                    double faturamentoMensal = Double.parseDouble(faturamentoMensalFormat);
                    faturamentosArray[i] = faturamentoMensal;
                } catch (DominioInvalidoException e) {
                    System.out.println("Erro:" + e.getMessage());
                    i--;
                } catch (NumberFormatException e) {
                    System.out.println("Faturamento do Mês " + (i + 1) + " precisa ser numérico");
                    i--;
                }
            }
            empresaCadastrada.setFaturamentos(faturamentosArray);

            System.out.println(empresaCadastrada);
            ServicoContabilidade.gerarRelatorioTributario(empresaCadastrada);

            try {
                File arquivo = GerenciadorArquivo.salvarRelatorio(empresaCadastrada);
                System.out.println("Relatorio salvo com sucesso -> " + arquivo.getAbsolutePath());
            } catch (RelatorioException | DominioInvalidoException e) {
                System.out.println(e.getMessage());
            }
        }
    }

    private static void validarOpcao(int opcao) {
        if (opcao <= 0 || opcao > 3) {
            throw new IllegalArgumentException("Opção " + opcao + " Não Existe");
        }
    }

}
