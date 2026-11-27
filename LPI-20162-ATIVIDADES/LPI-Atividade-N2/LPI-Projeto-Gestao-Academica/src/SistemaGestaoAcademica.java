import java.io.*;
import java.util.Scanner;

public class SistemaGestaoAcademica {

    static final int MAX_ESTUDANTES = 40;
    static final int MAX_DISCIPLINAS = 6;
    static final double MEDIA_MINIMA = 6.0;
    static final double FREQUENCIA_MINIMA = 75.0;
    static final double NOTA_NAO_LANCADA = -1.0;

    static final String ARQ_DISCIPLINAS = "disciplinas.txt";
    static final String ARQ_ESTUDANTES = "estudantes.txt";
    static final String ARQ_DESEMPENHO = "desempenho.txt";

    static final String[] NOMES_SITUACAO_MATRICULA = {"Matriculado", "Trancado"};

    static int[] ras = new int[MAX_ESTUDANTES];
    static String[] nomes = new String[MAX_ESTUDANTES];
    static int[] situacoes = new int[MAX_ESTUDANTES];
    static int qtdEstudantes = 0;

    static int[] codigosDisciplinas = new int[MAX_DISCIPLINAS];
    static String[] nomesDisciplinas = new String[MAX_DISCIPLINAS];
    static int[] cargasHorarias = new int[MAX_DISCIPLINAS];
    static int qtdDisciplinas = 0;

    static double[][] notasP1 = new double[MAX_ESTUDANTES][MAX_DISCIPLINAS];
    static double[][] notasP2 = new double[MAX_ESTUDANTES][MAX_DISCIPLINAS];
    static int[][] faltas = new int[MAX_ESTUDANTES][MAX_DISCIPLINAS];

    static Scanner sc = new Scanner(System.in);

    static int ignoradasDisciplinas = 0;
    static int ignoradasEstudantes = 0;
    static int ignoradasDesempenho = 0;

    public static void main(String[] args) {
        inicializarMatrizesVazias();
        carregarDados();

        int opcao;

        do {
            exibirMenu();
            opcao = lerOpcaoMenu();
            System.out.println();

            switch (opcao) {
                case 1:
                    cadastrarDisciplina();
                    break;
                case 2:
                    listarDisciplinas();
                    break;
                case 3:
                    cadastrarEstudante();
                    break;
                case 4:
                    alterarNomeEstudante();
                    break;
                case 5:
                    alterarMatricula();
                    break;
                case 6:
                    listarEstudantes();
                    break;
                case 7:
                    consultarEstudante();
                    break;
                case 8:
                    lancarNotas();
                    break;
                case 9:
                    lancarFaltas();
                    break;
                case 10:
                    emitirBoletim();
                    break;
                case 11:
                    relatorioPorDisciplina();
                    break;
                case 12:
                    relatorioMediaGeral();
                    break;
                case 13:
                    relatorioRisco();
                    break;
                case 14:
                    exportarBoletim();
                    break;
                case 0:
                    salvarDados();
                    System.out.println("Programa encerrado.");
                    break;
                default:
                    System.out.println("Opção inválida.");
            }

            if (opcao >= 1 && opcao <= 14) {
                pausar();
            }

        } while (opcao != 0);
    }

    static void exibirMenu() {
        System.out.println();
        System.out.println("============== INSTITUTO QUALIFICA MAIS - GESTÃO ACADÊMICA ==============");
        System.out.println(" CADASTROS");
        System.out.println("  1 - Cadastrar disciplina");
        System.out.println("  2 - Listar disciplinas");
        System.out.println("  3 - Cadastrar estudante");
        System.out.println("  4 - Alterar nome do estudante");
        System.out.println("  5 - Trancar ou reativar matrícula");
        System.out.println("  6 - Listar estudantes");
        System.out.println("  7 - Consultar estudante por RA");
        System.out.println(" LANÇAMENTOS");
        System.out.println("  8 - Lançar notas (P1 e P2)");
        System.out.println("  9 - Lançar faltas");
        System.out.println(" RELATÓRIOS");
        System.out.println(" 10 - Boletim do estudante");
        System.out.println(" 11 - Desempenho da turma por disciplina");
        System.out.println(" 12 - Média geral por estudante");
        System.out.println(" 13 - Estudantes em situação de risco");
        System.out.println(" ARQUIVOS");
        System.out.println(" 14 - Exportar boletim do estudante (arquivo)");
        System.out.println("  0 - Sair");
        System.out.println("============================================================================");
    }

    static int lerOpcaoMenu() {
        System.out.print("Escolha uma opção: ");
        try {
            return Integer.parseInt(sc.nextLine().trim());
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    static int lerInteiro(String mensagem, int min, int max) {
        while (true) {
            System.out.print(mensagem);
            String entrada = sc.nextLine().trim();

            try {
                int valor = Integer.parseInt(entrada);

                if (valor < min || valor > max) {
                    System.out.printf("Valor inválido. Digite um número inteiro entre %d e %d.%n", min, max);
                } else {
                    return valor;
                }
            } catch (NumberFormatException e) {
                System.out.println("Valor inválido. Digite um número inteiro.");
            }
        }
    }

    static double lerDecimal(String mensagem, double min, double max) {
        while (true) {
            System.out.print(mensagem);
            String entrada = sc.nextLine().trim().replace(",", ".");

            try {
                double valor = Double.parseDouble(entrada);

                if (!(valor >= min && valor <= max)) {
                    System.out.printf("Valor inválido. Digite um número entre %.1f e %.1f.%n", min, max);
                } else {
                    return valor;
                }
            } catch (NumberFormatException e) {
                System.out.println("Valor inválido. Digite um número real.");
            }
        }
    }

    static String lerTexto(String mensagem) {
        while (true) {
            System.out.print(mensagem);
            String texto = sc.nextLine().trim();

            if (texto.isEmpty()) {
                System.out.println("O texto não pode ficar vazio.");
            } else if (texto.contains(";")) {
                System.out.println("O texto não pode conter ';' porque esse caractere separa campos nos arquivos.");
            } else {
                return texto;
            }
        }
    }

    static boolean confirmar(String mensagem) {
        while (true) {
            System.out.print(mensagem + " (S/N)? ");
            String resposta = sc.nextLine().trim();

            if (resposta.equalsIgnoreCase("S")) {
                return true;
            }

            if (resposta.equalsIgnoreCase("N")) {
                return false;
            }

            System.out.println("Resposta inválida. Digite S ou N.");
        }
    }

    static void pausar() {
        System.out.println();
        System.out.print("Pressione ENTER para continuar...");
        sc.nextLine();
    }

    static int buscarIndiceEstudante(int ra) {
        for (int i = 0; i < qtdEstudantes; i++) {
            if (ras[i] == ra) {
                return i;
            }
        }
        return -1;
    }

    static int buscarIndiceDisciplina(int codigo) {
        for (int j = 0; j < qtdDisciplinas; j++) {
            if (codigosDisciplinas[j] == codigo) {
                return j;
            }
        }
        return -1;
    }

    // RN06
    static void inicializarMatrizesVazias() {
        for (int i = 0; i < MAX_ESTUDANTES; i++) {
            for (int j = 0; j < MAX_DISCIPLINAS; j++) {
                notasP1[i][j] = NOTA_NAO_LANCADA;
                notasP2[i][j] = NOTA_NAO_LANCADA;
                faltas[i][j] = 0;
            }
        }
    }

    // RN06
    static void inicializarDesempenho(int i) {
        for (int j = 0; j < MAX_DISCIPLINAS; j++) {
            notasP1[i][j] = NOTA_NAO_LANCADA;
            notasP2[i][j] = NOTA_NAO_LANCADA;
            faltas[i][j] = 0;
        }
    }

    // RN10
    static double calcularMedia(int i, int j) {
        if (notasP1[i][j] == NOTA_NAO_LANCADA || notasP2[i][j] == NOTA_NAO_LANCADA) {
            return NOTA_NAO_LANCADA;
        }
        return (notasP1[i][j] + notasP2[i][j]) / 2.0;
    }

    // RN11
    static double calcularFrequencia(int i, int j) {
        if (cargasHorarias[j] <= 0) {
            return 0.0;
        }
        return ((double) (cargasHorarias[j] - faltas[i][j]) / cargasHorarias[j]) * 100.0;
    }

    // RN12
    static String situacaoDisciplina(int i, int j) {
        double media = calcularMedia(i, j);
        double frequencia = calcularFrequencia(i, j);

        if (media == NOTA_NAO_LANCADA) {
            return "PENDENTE";
        }

        boolean notaOk = media >= MEDIA_MINIMA;
        boolean frequenciaOk = frequencia >= FREQUENCIA_MINIMA;

        if (notaOk && frequenciaOk) {
            return "APROVADO";
        } else if (!notaOk && frequenciaOk) {
            return "REPROVADO POR NOTA";
        } else if (notaOk) {
            return "REPROVADO POR FALTA";
        } else {
            return "REPROVADO POR NOTA E FALTA";
        }
    }

    // RN15
    static double calcularMediaGeral(int i) {
        double soma = 0.0;
        int quantidade = 0;

        for (int j = 0; j < qtdDisciplinas; j++) {
            double media = calcularMedia(i, j);

            if (media != NOTA_NAO_LANCADA) {
                soma += media;
                quantidade++;
            }
        }

        if (quantidade == 0) {
            return NOTA_NAO_LANCADA;
        }

        return soma / quantidade;
    }

    // RN16
    static boolean estaEmRisco(int i) {
        if (situacoes[i] != 1) {
            return false;
        }

        for (int j = 0; j < qtdDisciplinas; j++) {
            double media = calcularMedia(i, j);
            double frequencia = calcularFrequencia(i, j);

            if ((media != NOTA_NAO_LANCADA && media < MEDIA_MINIMA)
                    || frequencia < FREQUENCIA_MINIMA) {
                return true;
            }
        }

        return false;
    }

    static String textoSituacaoMatricula(int situacao) {
        if (situacao == 1) {
            return NOMES_SITUACAO_MATRICULA[0];
        }
        return NOMES_SITUACAO_MATRICULA[1];
    }

    // RF01 - Cadastrar disciplina (RN03–RN06, RN17)
    static void cadastrarDisciplina() {
        System.out.println("--- CADASTRAR DISCIPLINA ---");

        if (qtdDisciplinas >= MAX_DISCIPLINAS) {
            System.out.println("Limite máximo de disciplinas atingido.");
            return;
        }

        int codigo = lerInteiro("Código da disciplina (100 a 999): ", 100, 999);

        if (buscarIndiceDisciplina(codigo) != -1) {
            System.out.println("ERRO: código de disciplina já cadastrado.");
            return;
        }

        String nome = lerTexto("Nome da disciplina: ");
        int cargaHoraria = lerInteiro("Carga horária em aulas (20 a 200): ", 20, 200);

        int j = qtdDisciplinas;
        codigosDisciplinas[j] = codigo;
        nomesDisciplinas[j] = nome;
        cargasHorarias[j] = cargaHoraria;

        for (int i = 0; i < qtdEstudantes; i++) {
            notasP1[i][j] = NOTA_NAO_LANCADA;
            notasP2[i][j] = NOTA_NAO_LANCADA;
            faltas[i][j] = 0;
        }

        qtdDisciplinas++;

        if (salvarDisciplinas()) {
            System.out.println("Disciplina cadastrada com sucesso.");
            System.out.println("Dados gravados em " + ARQ_DISCIPLINAS + ".");
        }
    }

    // RF02 - Listar disciplinas
    static void listarDisciplinas() {
        System.out.println("--- LISTAR DISCIPLINAS ---");

        if (qtdDisciplinas == 0) {
            System.out.println("Nenhuma disciplina cadastrada.");
            return;
        }

        int somaCargas = 0;

        System.out.printf("%-8s %-35s %-12s%n", "CÓDIGO", "NOME", "CARGA");
        for (int j = 0; j < qtdDisciplinas; j++) {
            System.out.printf("%-8d %-35s %-12d%n",
                    codigosDisciplinas[j],
                    nomesDisciplinas[j],
                    cargasHorarias[j]);

            somaCargas += cargasHorarias[j];
        }

        System.out.println("Total de disciplinas: " + qtdDisciplinas);
        System.out.println("Soma das cargas horárias: " + somaCargas + " aulas");
    }

    // RF03 - Cadastrar estudante (RN01, RN02, RN05, RN06, RN17)
    static void cadastrarEstudante() {
        System.out.println("--- CADASTRAR ESTUDANTE ---");

        if (qtdEstudantes >= MAX_ESTUDANTES) {
            System.out.println("Limite máximo de estudantes atingido.");
            return;
        }

        int ra = lerInteiro("RA (10000 a 99999): ", 10000, 99999);

        if (buscarIndiceEstudante(ra) != -1) {
            System.out.println("ERRO: RA já cadastrado.");
            return;
        }

        String nome = lerTexto("Nome completo: ");

        int i = qtdEstudantes;
        ras[i] = ra;
        nomes[i] = nome;
        situacoes[i] = 1;

        inicializarDesempenho(i);
        qtdEstudantes++;

        if (salvarEstudantes()) {
            System.out.println("Estudante cadastrado com sucesso! Situação: Matriculado.");
            System.out.println("Dados gravados em " + ARQ_ESTUDANTES + ".");
        }
    }

    // RF04 - Alterar nome do estudante (RN02, RN09, RN17)
    static void alterarNomeEstudante() {
        System.out.println("--- ALTERAR NOME DO ESTUDANTE ---");

        if (qtdEstudantes == 0) {
            System.out.println("Nenhum estudante cadastrado.");
            return;
        }

        int ra = lerInteiro("RA: ", 10000, 99999);
        int i = buscarIndiceEstudante(ra);

        if (i == -1) {
            System.out.println("Estudante não encontrado.");
            return;
        }

        String nomeAnterior = nomes[i];
        String novoNome = lerTexto("Novo nome: ");

        nomes[i] = novoNome;

        if (salvarEstudantes()) {
            System.out.println("Nome alterado com sucesso.");
            System.out.println("Anterior: " + nomeAnterior);
            System.out.println("Novo: " + novoNome);
        }
    }

    // RF05 - Trancar ou reativar matrícula (RN09, RN13, RN17)
    static void alterarMatricula() {
        System.out.println("--- TRANCAR / REATIVAR MATRÍCULA ---");

        if (qtdEstudantes == 0) {
            System.out.println("Nenhum estudante cadastrado.");
            return;
        }

        int ra = lerInteiro("RA: ", 10000, 99999);
        int i = buscarIndiceEstudante(ra);

        if (i == -1) {
            System.out.println("Estudante não encontrado.");
            return;
        }

        System.out.println("Estudante: " + nomes[i]);
        System.out.println("Situação atual: " + textoSituacaoMatricula(situacoes[i]));

        if (situacoes[i] == 1) {
            if (confirmar("Confirma o trancamento da matrícula")) {
                situacoes[i] = 2;

                if (salvarEstudantes()) {
                    System.out.println("Matrícula trancada com sucesso.");
                }
            } else {
                System.out.println("Operação cancelada.");
            }
        } else {
            if (confirmar("Confirma a reativação da matrícula")) {
                situacoes[i] = 1;

                if (salvarEstudantes()) {
                    System.out.println("Matrícula reativada com sucesso.");
                }
            } else {
                System.out.println("Operação cancelada.");
            }
        }
    }

    // RF06 - Listar estudantes
    static void listarEstudantes() {
        System.out.println("--- LISTAR ESTUDANTES ---");

        if (qtdEstudantes == 0) {
            System.out.println("Nenhum estudante cadastrado.");
            return;
        }

        int matriculados = 0;
        int trancados = 0;

        System.out.printf("%-8s %-35s %-15s%n", "RA", "NOME", "SITUAÇÃO");

        for (int i = 0; i < qtdEstudantes; i++) {
            System.out.printf("%-8d %-35s %-15s%n",
                    ras[i],
                    nomes[i],
                    textoSituacaoMatricula(situacoes[i]));

            if (situacoes[i] == 1) {
                matriculados++;
            } else {
                trancados++;
            }
        }

        System.out.println("Matriculados: " + matriculados);
        System.out.println("Trancados: " + trancados);
    }

    // RF07 - Consultar estudante (RN10, RN12, RN15)
    static void consultarEstudante() {
        System.out.println("--- CONSULTAR ESTUDANTE POR RA ---");

        int ra = lerInteiro("RA: ", 10000, 99999);
        int i = buscarIndiceEstudante(ra);

        if (i == -1) {
            System.out.println("Estudante não encontrado.");
            return;
        }

        int aprovadas = 0;
        int reprovadas = 0;
        int pendentes = 0;

        for (int j = 0; j < qtdDisciplinas; j++) {
            String situacao = situacaoDisciplina(i, j);

            if (situacao.equals("APROVADO")) {
                aprovadas++;
            } else if (situacao.equals("PENDENTE")) {
                pendentes++;
            } else {
                reprovadas++;
            }
        }

        double mediaGeral = calcularMediaGeral(i);

        System.out.println("RA: " + ras[i]);
        System.out.println("Nome: " + nomes[i]);
        System.out.println("Matrícula: " + textoSituacaoMatricula(situacoes[i]));

        if (mediaGeral == NOTA_NAO_LANCADA) {
            System.out.println("Média geral: sem notas");
        } else {
            System.out.printf("Média geral: %.2f%n", mediaGeral);
        }

        System.out.println("Disciplinas aprovadas: " + aprovadas);
        System.out.println("Disciplinas reprovadas: " + reprovadas);
        System.out.println("Disciplinas pendentes: " + pendentes);
    }

    // RF08 - Lançar notas (RN07, RN09, RN10, RN17)
    static void lancarNotas() {
        System.out.println("--- LANÇAR NOTAS ---");

        if (qtdEstudantes == 0) {
            System.out.println("Nenhum estudante cadastrado.");
            return;
        }

        if (qtdDisciplinas == 0) {
            System.out.println("Nenhuma disciplina cadastrada.");
            return;
        }

        int ra = lerInteiro("RA: ", 10000, 99999);
        int i = buscarIndiceEstudante(ra);

        if (i == -1) {
            System.out.println("Estudante não encontrado.");
            return;
        }

        System.out.println("Estudante: " + nomes[i]);

        if (situacoes[i] != 1) {
            System.out.println("ERRO: a matrícula deste estudante está TRANCADA. Lançamento não permitido.");
            return;
        }

        int codigo = lerInteiro("Código da disciplina: ", 100, 999);
        int j = buscarIndiceDisciplina(codigo);

        if (j == -1) {
            System.out.println("Disciplina não encontrada.");
            return;
        }

        System.out.println("Disciplina: " + nomesDisciplinas[j]);

        if (notasP1[i][j] != NOTA_NAO_LANCADA || notasP2[i][j] != NOTA_NAO_LANCADA) {
            System.out.printf("Notas atuais: P1 = %.2f | P2 = %.2f%n",
                    notasP1[i][j], notasP2[i][j]);

            if (!confirmar("Deseja substituir as notas já lançadas")) {
                System.out.println("Operação cancelada.");
                return;
            }
        }

        double p1 = lerDecimal("Nota da P1 (0 a 10): ", 0.0, 10.0);
        double p2 = lerDecimal("Nota da P2 (0 a 10): ", 0.0, 10.0);

        notasP1[i][j] = p1;
        notasP2[i][j] = p2;

        if (salvarDesempenho()) {
            System.out.printf("Notas lançadas. Média final: %.2f%n", calcularMedia(i, j));
            System.out.println("Dados gravados em " + ARQ_DESEMPENHO + ".");
        }
    }

    // RF09 - Lançar faltas (RN08, RN09, RN11, RN17)
    static void lancarFaltas() {
        System.out.println("--- LANÇAR FALTAS ---");

        if (qtdEstudantes == 0) {
            System.out.println("Nenhum estudante cadastrado.");
            return;
        }

        if (qtdDisciplinas == 0) {
            System.out.println("Nenhuma disciplina cadastrada.");
            return;
        }

        int ra = lerInteiro("RA: ", 10000, 99999);
        int i = buscarIndiceEstudante(ra);

        if (i == -1) {
            System.out.println("Estudante não encontrado.");
            return;
        }

        System.out.println("Estudante: " + nomes[i]);

        if (situacoes[i] != 1) {
            System.out.println("ERRO: a matrícula deste estudante está TRANCADA. Lançamento não permitido.");
            return;
        }

        int codigo = lerInteiro("Código da disciplina: ", 100, 999);
        int j = buscarIndiceDisciplina(codigo);

        if (j == -1) {
            System.out.println("Disciplina não encontrada.");
            return;
        }

        System.out.println("Disciplina: " + nomesDisciplinas[j]);
        System.out.println("Carga horária: " + cargasHorarias[j] + " aulas");

        int totalFaltas = lerInteiro(
                "Total de faltas (0 a " + cargasHorarias[j] + "): ",
                0,
                cargasHorarias[j]);

        faltas[i][j] = totalFaltas;

        if (salvarDesempenho()) {
            double frequencia = calcularFrequencia(i, j);

            System.out.printf("Faltas lançadas. Frequência: %.1f%%%n", frequencia);

            if (frequencia < FREQUENCIA_MINIMA) {
                System.out.printf("*** ALERTA: frequência abaixo do mínimo de %.0f%%. ***%n",
                        FREQUENCIA_MINIMA);
            }

            System.out.println("Dados gravados em " + ARQ_DESEMPENHO + ".");
        }
    }

    // RF10 - Emitir boletim (RN10–RN12, RN15)
    static void emitirBoletim() {
        System.out.println("--- BOLETIM DO ESTUDANTE ---");

        int ra = lerInteiro("RA: ", 10000, 99999);
        int i = buscarIndiceEstudante(ra);

        if (i == -1) {
            System.out.println("Estudante não encontrado.");
            return;
        }

        exibirBoletimNaTela(i);
    }

    static void exibirBoletimNaTela(int i) {
        System.out.println("RA: " + ras[i] + " - " + nomes[i]
                + " (" + textoSituacaoMatricula(situacoes[i]) + ")");

        if (qtdDisciplinas == 0) {
            System.out.println("Nenhuma disciplina cadastrada.");
            return;
        }

        System.out.printf("%-28s %6s %6s %7s %7s %9s %-28s%n",
                "Disciplina", "P1", "P2", "Média", "Faltas", "Freq.(%)", "Situação");

        int aprovadas = 0;
        int reprovadas = 0;
        int pendentes = 0;

        for (int j = 0; j < qtdDisciplinas; j++) {
            String p1 = notasP1[i][j] == NOTA_NAO_LANCADA ? "--" : String.format("%.1f", notasP1[i][j]);
            String p2 = notasP2[i][j] == NOTA_NAO_LANCADA ? "--" : String.format("%.1f", notasP2[i][j]);

            double media = calcularMedia(i, j);
            String mediaTexto = media == NOTA_NAO_LANCADA ? "--" : String.format("%.2f", media);
            double frequencia = calcularFrequencia(i, j);
            String situacao = situacaoDisciplina(i, j);

            System.out.printf("%-28s %6s %6s %7s %7d %9.1f %-28s%n",
                    nomesDisciplinas[j],
                    p1,
                    p2,
                    mediaTexto,
                    faltas[i][j],
                    frequencia,
                    situacao);

            if (situacao.equals("APROVADO")) {
                aprovadas++;
            } else if (situacao.equals("PENDENTE")) {
                pendentes++;
            } else {
                reprovadas++;
            }
        }

        double mediaGeral = calcularMediaGeral(i);

        if (mediaGeral == NOTA_NAO_LANCADA) {
            System.out.println("Média geral: sem notas"
                    + " | Aprovadas: " + aprovadas
                    + " | Reprovadas: " + reprovadas
                    + " | Pendentes: " + pendentes);
        } else {
            System.out.printf("Média geral: %.2f | Aprovadas: %d | Reprovadas: %d | Pendentes: %d%n",
                    mediaGeral, aprovadas, reprovadas, pendentes);
        }
    }

    // RF11 - Relatório por disciplina (RN10–RN13)
    static void relatorioPorDisciplina() {
        System.out.println("--- DESEMPENHO DA TURMA POR DISCIPLINA ---");

        if (qtdDisciplinas == 0) {
            System.out.println("Nenhuma disciplina cadastrada.");
            return;
        }

        int codigo = lerInteiro("Código da disciplina: ", 100, 999);
        int j = buscarIndiceDisciplina(codigo);

        if (j == -1) {
            System.out.println("Disciplina não encontrada.");
            return;
        }

        System.out.println("Disciplina: " + nomesDisciplinas[j]
                + " (" + cargasHorarias[j] + " aulas)");

        System.out.printf("%-8s %-30s %8s %10s %-28s%n",
                "RA", "Nome", "Média", "Freq.(%)", "Situação");

        double somaMedias = 0.0;
        int qtdMedias = 0;
        double maiorMedia = -1.0;
        double menorMedia = 11.0;
        int indiceMaior = -1;
        int indiceMenor = -1;

        int aprovados = 0;
        int reprovados = 0;
        int pendentes = 0;
        int matriculados = 0;

        for (int i = 0; i < qtdEstudantes; i++) {
            if (situacoes[i] != 1) {
                continue;
            }

            matriculados++;

            double media = calcularMedia(i, j);
            double frequencia = calcularFrequencia(i, j);
            String situacao = situacaoDisciplina(i, j);
            String mediaTexto = media == NOTA_NAO_LANCADA ? "--" : String.format("%.2f", media);

            System.out.printf("%-8d %-30s %8s %10.1f %-28s%n",
                    ras[i], nomes[i], mediaTexto, frequencia, situacao);

            if (media != NOTA_NAO_LANCADA) {
                somaMedias += media;
                qtdMedias++;

                if (media > maiorMedia) {
                    maiorMedia = media;
                    indiceMaior = i;
                }

                if (media < menorMedia) {
                    menorMedia = media;
                    indiceMenor = i;
                }
            }

            if (situacao.equals("APROVADO")) {
                aprovados++;
            } else if (situacao.equals("PENDENTE")) {
                pendentes++;
            } else {
                reprovados++;
            }
        }

        if (matriculados == 0) {
            System.out.println("Nenhum estudante matriculado.");
            return;
        }

        if (qtdMedias == 0) {
            System.out.println("Não há notas lançadas nesta disciplina.");
        } else {
            System.out.printf("Média da turma: %.2f%n", somaMedias / qtdMedias);
            System.out.printf("Maior média: %.2f (%s)%n", maiorMedia, nomes[indiceMaior]);
            System.out.printf("Menor média: %.2f (%s)%n", menorMedia, nomes[indiceMenor]);
        }

        System.out.printf("Aprovados: %d | Reprovados: %d | Pendentes: %d%n",
                aprovados, reprovados, pendentes);
    }

    // RF12 - Relatório de média geral (RN13, RN15)
    static void relatorioMediaGeral() {
        System.out.println("--- MÉDIA GERAL POR ESTUDANTE ---");

        if (qtdEstudantes == 0) {
            System.out.println("Nenhum estudante cadastrado.");
            return;
        }

        System.out.printf("%-8s %-30s %-14s %-12s%n",
                "RA", "Nome", "Média geral", "Aprovadas");

        double somaMediasGerais = 0.0;
        int qtdComMedia = 0;
        double maiorMedia = -1.0;
        int indiceMelhor = -1;
        int matriculados = 0;

        for (int i = 0; i < qtdEstudantes; i++) {
            if (situacoes[i] != 1) {
                continue;
            }

            matriculados++;

            double mediaGeral = calcularMediaGeral(i);
            int aprovadas = 0;

            for (int j = 0; j < qtdDisciplinas; j++) {
                if (situacaoDisciplina(i, j).equals("APROVADO")) {
                    aprovadas++;
                }
            }

            if (mediaGeral == NOTA_NAO_LANCADA) {
                System.out.printf("%-8d %-30s %-14s %-12d%n",
                        ras[i], nomes[i], "sem notas", aprovadas);
            } else {
                System.out.printf("%-8d %-30s %-14.2f %-12d%n",
                        ras[i], nomes[i], mediaGeral, aprovadas);

                somaMediasGerais += mediaGeral;
                qtdComMedia++;

                if (mediaGeral > maiorMedia) {
                    maiorMedia = mediaGeral;
                    indiceMelhor = i;
                }
            }
        }

        if (matriculados == 0) {
            System.out.println("Nenhum estudante matriculado.");
            return;
        }

        if (qtdComMedia == 0) {
            System.out.println("Nenhum estudante possui notas lançadas.");
        } else {
            System.out.printf("Média geral da turma: %.2f%n", somaMediasGerais / qtdComMedia);
            System.out.printf("Melhor desempenho: %.2f (%s)%n", maiorMedia, nomes[indiceMelhor]);
        }
    }

    // RF13 - Relatório de risco (RN11, RN13, RN16)
    static void relatorioRisco() {
        System.out.println("--- ESTUDANTES EM SITUAÇÃO DE RISCO ---");

        int totalEmRisco = 0;

        for (int i = 0; i < qtdEstudantes; i++) {
            if (!estaEmRisco(i)) {
                continue;
            }

            totalEmRisco++;
            System.out.println(ras[i] + " - " + nomes[i]);

            for (int j = 0; j < qtdDisciplinas; j++) {
                double media = calcularMedia(i, j);
                double frequencia = calcularFrequencia(i, j);

                boolean riscoNota = media != NOTA_NAO_LANCADA && media < MEDIA_MINIMA;
                boolean riscoFrequencia = frequencia < FREQUENCIA_MINIMA;

                if (riscoNota || riscoFrequencia) {
                    System.out.print("   " + nomesDisciplinas[j] + ": ");

                    if (riscoNota) {
                        System.out.printf("média %.2f", media);
                    }

                    if (riscoNota && riscoFrequencia) {
                        System.out.print("; ");
                    }

                    if (riscoFrequencia) {
                        System.out.printf("frequência %.1f%%", frequencia);
                    }

                    System.out.println();
                }
            }
        }

        if (totalEmRisco == 0) {
            System.out.println("Nenhum estudante em situação de risco.");
        } else {
            System.out.println("Total de estudantes em risco: " + totalEmRisco);
        }
    }

    // RF14 - Exportar boletim (RN10–RN12, RN15, RN17)
    static void exportarBoletim() {
        System.out.println("--- EXPORTAR BOLETIM ---");

        int ra = lerInteiro("RA: ", 10000, 99999);
        int i = buscarIndiceEstudante(ra);

        if (i == -1) {
            System.out.println("Estudante não encontrado.");
            return;
        }

        String nomeArquivo = "boletim_" + ra + ".txt";

        try (BufferedWriter bw = new BufferedWriter(new FileWriter(nomeArquivo))) {
            bw.write("INSTITUTO QUALIFICA MAIS - BOLETIM ESCOLAR");
            bw.newLine();
            bw.write("Curso: Qualificação em Assistente Administrativo");
            bw.newLine();
            bw.write("RA: " + ras[i] + " - " + nomes[i]
                    + " (" + textoSituacaoMatricula(situacoes[i]) + ")");
            bw.newLine();
            bw.newLine();

            String cabecalho = String.format("%-28s %6s %6s %7s %7s %9s %-28s",
                    "Disciplina", "P1", "P2", "Média", "Faltas", "Freq.(%)", "Situação");
            bw.write(cabecalho);
            bw.newLine();

            int aprovadas = 0;
            int reprovadas = 0;
            int pendentes = 0;

            for (int j = 0; j < qtdDisciplinas; j++) {
                String p1 = notasP1[i][j] == NOTA_NAO_LANCADA
                        ? "--" : String.format("%.1f", notasP1[i][j]);

                String p2 = notasP2[i][j] == NOTA_NAO_LANCADA
                        ? "--" : String.format("%.1f", notasP2[i][j]);

                double media = calcularMedia(i, j);
                String mediaTexto = media == NOTA_NAO_LANCADA
                        ? "--" : String.format("%.2f", media);

                double frequencia = calcularFrequencia(i, j);
                String situacao = situacaoDisciplina(i, j);

                String linha = String.format("%-28s %6s %6s %7s %7d %9.1f %-28s",
                        nomesDisciplinas[j],
                        p1,
                        p2,
                        mediaTexto,
                        faltas[i][j],
                        frequencia,
                        situacao);

                bw.write(linha);
                bw.newLine();

                if (situacao.equals("APROVADO")) {
                    aprovadas++;
                } else if (situacao.equals("PENDENTE")) {
                    pendentes++;
                } else {
                    reprovadas++;
                }
            }

            double mediaGeral = calcularMediaGeral(i);

            bw.newLine();

            if (mediaGeral == NOTA_NAO_LANCADA) {
                bw.write("Média geral: sem notas"
                        + " | Aprovadas: " + aprovadas
                        + " | Reprovadas: " + reprovadas
                        + " | Pendentes: " + pendentes);
            } else {
                bw.write(String.format(
                        "Média geral: %.2f | Aprovadas: %d | Reprovadas: %d | Pendentes: %d",
                        mediaGeral, aprovadas, reprovadas, pendentes));
            }

            bw.newLine();

        } catch (IOException e) {
            System.out.println("ERRO: não foi possível exportar o boletim.");
            System.out.println("Motivo: " + e.getMessage());
            return;
        }
        System.out.println("Boletim exportado para " + nomeArquivo + ".");
    }

    // RF15 - Carregar dados (RN06, RN18, RN19)
    static void carregarDados() {
        System.out.println("=== CARREGANDO DADOS ===");

        int disciplinasCarregadas = carregarDisciplinas();
        int estudantesCarregados = carregarEstudantes();
        int desempenhosCarregados = carregarDesempenho();

        System.out.printf("%s: %d registro(s) carregado(s), %d linha(s) ignorada(s)%n",
                ARQ_DISCIPLINAS, disciplinasCarregadas, ignoradasDisciplinas);

        System.out.printf("%s: %d registro(s) carregado(s), %d linha(s) ignorada(s)%n",
                ARQ_ESTUDANTES, estudantesCarregados, ignoradasEstudantes);

        System.out.printf("%s: %d registro(s) carregado(s), %d linha(s) ignorada(s)%n",
                ARQ_DESEMPENHO, desempenhosCarregados, ignoradasDesempenho);
    }

    // RN18
    static int carregarDisciplinas() {
        ignoradasDisciplinas = 0;
        int carregadas = 0;

        try (BufferedReader br = new BufferedReader(new FileReader(ARQ_DISCIPLINAS))) {
            String linha = br.readLine();
            int numeroLinha = 1;

            while ((linha = br.readLine()) != null) {
                numeroLinha++;

                if (linha.trim().isEmpty()) {
                    continue;
                }

                if (qtdDisciplinas >= MAX_DISCIPLINAS) {
                    ignoradasDisciplinas++;
                    while ((linha = br.readLine()) != null) {
                        if (!linha.trim().isEmpty()) ignoradasDisciplinas++;
                    }
                    System.out.println(ARQ_DISCIPLINAS + ": capacidade máxima atingida. Linhas ignoradas no total: " + ignoradasDisciplinas);
                    break;
                }

                try {
                    String[] campos = linha.split(";", -1);

                    if (campos.length != 3) {
                        ignoradasDisciplinas++;
                        System.out.println(ARQ_DISCIPLINAS + ": linha " + numeroLinha
                                + " ignorada - " + "quantidade de campos incorreta");
                        continue;
                    }

                    int codigo = Integer.parseInt(campos[0].trim());
                    String nome = campos[1].trim();
                    int carga = Integer.parseInt(campos[2].trim());

                    if (codigo < 100 || codigo > 999) {
                        ignoradasDisciplinas++;
                        System.out.println(ARQ_DISCIPLINAS + ": linha " + numeroLinha
                                + " ignorada - " + "código fora da faixa 100 a 999");
                        continue;
                    }

                    if (buscarIndiceDisciplina(codigo) != -1) {
                        ignoradasDisciplinas++;
                        System.out.println(ARQ_DISCIPLINAS + ": linha " + numeroLinha
                                + " ignorada - " + "código de disciplina duplicado");
                        continue;
                    }

                    if (nome.isEmpty() || nome.contains(";")) {
                        ignoradasDisciplinas++;
                        System.out.println(ARQ_DISCIPLINAS + ": linha " + numeroLinha
                                + " ignorada - " + "nome inválido");
                        continue;
                    }

                    if (carga < 20 || carga > 200) {
                        ignoradasDisciplinas++;
                        System.out.println(ARQ_DISCIPLINAS + ": linha " + numeroLinha
                                + " ignorada - " + "carga horária fora da faixa 20 a 200");
                        continue;
                    }

                    int j = qtdDisciplinas;
                    codigosDisciplinas[j] = codigo;
                    nomesDisciplinas[j] = nome;
                    cargasHorarias[j] = carga;
                    qtdDisciplinas++;
                    carregadas++;

                } catch (NumberFormatException | ArrayIndexOutOfBoundsException e) {
                    ignoradasDisciplinas++;
                    System.out.println(ARQ_DISCIPLINAS + ": linha " + numeroLinha
                            + " ignorada - " + e.getMessage());
                }
            }

        } catch (FileNotFoundException e) {
            System.out.println("Arquivo " + ARQ_DISCIPLINAS
                    + " não encontrado. Iniciando com cadastro vazio.");
        } catch (IOException e) {
            System.out.println("Erro ao ler " + ARQ_DISCIPLINAS + ": " + e.getMessage());
        }

        return carregadas;
    }

    // RN18
    static int carregarEstudantes() {
        ignoradasEstudantes = 0;
        int carregados = 0;

        try (BufferedReader br = new BufferedReader(new FileReader(ARQ_ESTUDANTES))) {
            String linha = br.readLine();
            int numeroLinha = 1;

            while ((linha = br.readLine()) != null) {
                numeroLinha++;

                if (linha.trim().isEmpty()) {
                    continue;
                }

                if (qtdEstudantes >= MAX_ESTUDANTES) {
                    ignoradasEstudantes++;
                    while ((linha = br.readLine()) != null) {
                        if (!linha.trim().isEmpty()) ignoradasEstudantes++;
                    }
                    System.out.println(ARQ_ESTUDANTES + ": capacidade máxima atingida. Linhas ignoradas no total: " + ignoradasEstudantes);
                    break;
                }

                try {
                    String[] campos = linha.split(";", -1);

                    if (campos.length != 3) {
                        ignoradasEstudantes++;
                        System.out.println(ARQ_ESTUDANTES + ": linha " + numeroLinha
                                + " ignorada - " + "quantidade de campos incorreta");
                        continue;
                    }

                    int ra = Integer.parseInt(campos[0].trim());
                    String nome = campos[1].trim();
                    int situacao = Integer.parseInt(campos[2].trim());

                    if (ra < 10000 || ra > 99999) {
                        ignoradasEstudantes++;
                        System.out.println(ARQ_ESTUDANTES + ": linha " + numeroLinha
                                + " ignorada - " + "RA fora da faixa 10000 a 99999");
                        continue;
                    }

                    if (buscarIndiceEstudante(ra) != -1) {
                        ignoradasEstudantes++;
                        System.out.println(ARQ_ESTUDANTES + ": linha " + numeroLinha
                                + " ignorada - " + "RA duplicado");
                        continue;
                    }

                    if (nome.isEmpty() || nome.contains(";")) {
                        ignoradasEstudantes++;
                        System.out.println(ARQ_ESTUDANTES + ": linha " + numeroLinha
                                + " ignorada - " + "nome inválido");
                        continue;
                    }

                    if (situacao != 1 && situacao != 2) {
                        ignoradasEstudantes++;
                        System.out.println(ARQ_ESTUDANTES + ": linha " + numeroLinha
                                + " ignorada - " + "situação deve ser 1 ou 2");
                        continue;
                    }

                    int i = qtdEstudantes;
                    ras[i] = ra;
                    nomes[i] = nome;
                    situacoes[i] = situacao;
                    inicializarDesempenho(i);

                    qtdEstudantes++;
                    carregados++;

                } catch (NumberFormatException | ArrayIndexOutOfBoundsException e) {
                    ignoradasEstudantes++;
                    System.out.println(ARQ_ESTUDANTES + ": linha " + numeroLinha
                            + " ignorada - " + e.getMessage());
                }
            }

        } catch (FileNotFoundException e) {
            System.out.println("Arquivo " + ARQ_ESTUDANTES
                    + " não encontrado. Iniciando com cadastro vazio.");
        } catch (IOException e) {
            System.out.println("Erro ao ler " + ARQ_ESTUDANTES + ": " + e.getMessage());
        }

        return carregados;
    }

    // RN18, RN19
    static int carregarDesempenho() {
        ignoradasDesempenho = 0;
        int carregados = 0;

        boolean[][] parCarregado = new boolean[MAX_ESTUDANTES][MAX_DISCIPLINAS];

        try (BufferedReader br = new BufferedReader(new FileReader(ARQ_DESEMPENHO))) {
            String linha = br.readLine();
            int numeroLinha = 1;

            while ((linha = br.readLine()) != null) {
                numeroLinha++;

                if (linha.trim().isEmpty()) {
                    continue;
                }

                try {
                    String[] campos = linha.split(";", -1);

                    if (campos.length != 5) {
                        ignoradasDesempenho++;
                        System.out.println(ARQ_DESEMPENHO + ": linha " + numeroLinha
                                + " ignorada - " + "quantidade de campos incorreta");
                        continue;
                    }

                    int ra = Integer.parseInt(campos[0].trim());
                    int codigo = Integer.parseInt(campos[1].trim());
                    double p1 = Double.parseDouble(campos[2].trim());
                    double p2 = Double.parseDouble(campos[3].trim());
                    int totalFaltas = Integer.parseInt(campos[4].trim());

                    int i = buscarIndiceEstudante(ra);
                    int j = buscarIndiceDisciplina(codigo);

                    if (i == -1) {
                        ignoradasDesempenho++;
                        System.out.println(ARQ_DESEMPENHO + ": linha " + numeroLinha
                                + " ignorada - " + "RA " + ra + " não cadastrado");
                        continue;
                    }

                    if (j == -1) {
                        ignoradasDesempenho++;
                        System.out.println(ARQ_DESEMPENHO + ": linha " + numeroLinha
                                + " ignorada - " + "disciplina " + codigo + " não cadastrada");
                        continue;
                    }

                    boolean p1Valida = p1 == NOTA_NAO_LANCADA || (p1 >= 0.0 && p1 <= 10.0);
                    boolean p2Valida = p2 == NOTA_NAO_LANCADA || (p2 >= 0.0 && p2 <= 10.0);

                    if (!p1Valida || !p2Valida) {
                        ignoradasDesempenho++;
                        System.out.println(ARQ_DESEMPENHO + ": linha " + numeroLinha
                                + " ignorada - " + "nota fora da faixa");
                        continue;
                    }


                    if (totalFaltas < 0 || totalFaltas > cargasHorarias[j]) {
                        ignoradasDesempenho++;
                        System.out.println(ARQ_DESEMPENHO + ": linha " + numeroLinha
                                + " ignorada - " + "faltas fora da faixa permitida");
                        continue;
                    }

                    if (parCarregado[i][j]) {
                        System.out.println(ARQ_DESEMPENHO + ": linha " + numeroLinha
                                + " - par estudante/disciplina repetido; prevalece a última ocorrência.");
                    }

                    notasP1[i][j] = p1;
                    notasP2[i][j] = p2;
                    faltas[i][j] = totalFaltas;
                    parCarregado[i][j] = true;
                    carregados++;

                } catch (NumberFormatException | ArrayIndexOutOfBoundsException e) {
                    ignoradasDesempenho++;
                    System.out.println(ARQ_DESEMPENHO + ": linha " + numeroLinha
                            + " ignorada - " + e.getMessage());
                }
            }

        } catch (FileNotFoundException e) {
            System.out.println("Arquivo " + ARQ_DESEMPENHO
                    + " não encontrado. Nenhuma nota ou falta lançada.");
        } catch (IOException e) {
            System.out.println("Erro ao ler " + ARQ_DESEMPENHO + ": " + e.getMessage());
        }

        return carregados;
    }

    static boolean salvarDisciplinas() {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(ARQ_DISCIPLINAS))) {
            bw.write("CODIGO;NOME;CARGA_HORARIA");
            bw.newLine();

            for (int j = 0; j < qtdDisciplinas; j++) {
                bw.write(codigosDisciplinas[j] + ";"
                        + nomesDisciplinas[j] + ";"
                        + cargasHorarias[j]);
                bw.newLine();
            }

            return true;

        } catch (IOException e) {
            System.out.println("ATENÇÃO: não foi possível gravar o arquivo "
                    + ARQ_DISCIPLINAS + " (" + e.getMessage() + ").");
            System.out.println("Os dados permanecem apenas em memória.");
            return false;
        }
    }

    static boolean salvarEstudantes() {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(ARQ_ESTUDANTES))) {
            bw.write("RA;NOME;SITUACAO");
            bw.newLine();

            for (int i = 0; i < qtdEstudantes; i++) {
                bw.write(ras[i] + ";"
                        + nomes[i] + ";"
                        + situacoes[i]);
                bw.newLine();
            }

            return true;

        } catch (IOException e) {
            System.out.println("ATENÇÃO: não foi possível gravar o arquivo "
                    + ARQ_ESTUDANTES + " (" + e.getMessage() + ").");
            System.out.println("Os dados permanecem apenas em memória.");
            return false;
        }
    }

    static boolean salvarDesempenho() {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(ARQ_DESEMPENHO))) {
            bw.write("RA;CODIGO_DISCIPLINA;P1;P2;FALTAS");
            bw.newLine();

            for (int i = 0; i < qtdEstudantes; i++) {
                for (int j = 0; j < qtdDisciplinas; j++) {
                    bw.write(ras[i] + ";"
                            + codigosDisciplinas[j] + ";"
                            + notasP1[i][j] + ";"
                            + notasP2[i][j] + ";"
                            + faltas[i][j]);
                    bw.newLine();
                }
            }

            return true;

        } catch (IOException e) {
            System.out.println("ATENÇÃO: não foi possível gravar o arquivo "
                    + ARQ_DESEMPENHO + " (" + e.getMessage() + ").");
            System.out.println("Os dados permanecem apenas em memória.");
            return false;
        }
    }

    // RF16 - Gravar dados (RN17)
    static void salvarDados() {
        salvarDisciplinas();
        salvarEstudantes();
        salvarDesempenho();
    }
}
