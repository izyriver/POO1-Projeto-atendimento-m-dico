import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.PriorityQueue;
import java.util.Random;
import java.util.Scanner;
import java.util.concurrent.atomic.AtomicInteger;


public class AtendimentoMedicoSingleFile {

    public static void main(String[] args) {
        FilaAtendimento sistema = new FilaAtendimento();
        Scanner scanner = new Scanner(System.in);

       
        sistema.carregarFilaInicial();

        int opcao = -1;
        while (opcao != 0) {
            exibirMenu();
            try {
             
                opcao = Integer.parseInt(scanner.nextLine());

                switch (opcao) {
                    case 1:
                        adicionarNovoPaciente(scanner, sistema);
                        break;
                    case 2:
                        chamarProximo(scanner, sistema);
                        break;
                    case 3:
                        sistema.mostrarFilaDeEspera();
                        break;
                    case 4:
                        sistema.mostrarHistoricoDeAtendidos();
                        break;
                    case 0:
                        System.out.println("Encerrando o sistema...");
                        break;
                    default:
                        System.out.println("Opção inválida. Tente novamente.");
                }
            } catch (NumberFormatException e) {
                System.out.println("Erro: por favor, digite um número válido.");
            }
        }
        scanner.close();
    }

    private static void exibirMenu() {
        System.out.println("\n--- Sistema de Atendimento Médico ---");
        System.out.println("1. Inserir novo paciente na fila");
        System.out.println("2. Chamar próximo paciente para atendimento");
        System.out.println("3. Mostrar fila de espera");
        System.out.println("4. Mostrar histórico de pacientes atendidos");
        System.out.println("0. Sair do sistema");
        System.out.print("Escolha uma opção: ");
    }

    private static void adicionarNovoPaciente(Scanner scanner, FilaAtendimento sistema) {
        System.out.print("Digite o nome do paciente: ");
        String nome = scanner.nextLine();

        System.out.println("Escolha a prioridade:");
        for (Prioridade p : Prioridade.values()) {
            System.out.printf("%d. %s (%s)\n", p.ordinal() + 1, p.name(), p.getDescricao());
        }
        System.out.print("Opção de prioridade: ");
        try {
            int prioridadeOpcao = Integer.parseInt(scanner.nextLine());
            if (prioridadeOpcao > 0 && prioridadeOpcao <= Prioridade.values().length) {
                Prioridade prioridadeEscolhida = Prioridade.values()[prioridadeOpcao - 1];
                sistema.adicionarPaciente(nome, prioridadeEscolhida);
            } else {
                System.out.println("Prioridade inválida. Paciente não adicionado.");
            }
        } catch (NumberFormatException e) {
             System.out.println("Entrada inválida. Por favor, digite um número.");
        }
    }

    private static void chamarProximo(Scanner scanner, FilaAtendimento sistema) {
        List<Medico> medicos = sistema.getMedicos();
        if (medicos.isEmpty()) {
            System.out.println("Não há médicos cadastrados no sistema.");
            return;
        }

        System.out.println("\nEscolha o médico que está atendendo:");
        for (int i = 0; i < medicos.size(); i++) {
            System.out.printf("%d. %s\n", i + 1, medicos.get(i));
        }
        System.out.print("Opção de médico: ");
        try {
            int medicoOpcao = Integer.parseInt(scanner.nextLine());
            if (medicoOpcao > 0 && medicoOpcao <= medicos.size()) {
                Medico medicoEscolhido = medicos.get(medicoOpcao - 1);
                Paciente pacienteAtendido = sistema.chamarProximoPaciente(medicoEscolhido);

                if (pacienteAtendido != null) {
                    System.out.println("\n[ATENDIMENTO] Próximo paciente chamado:");
                    System.out.println(pacienteAtendido);
                } else {
                    System.out.println("\nNão há pacientes na fila para atender.");
                }
            } else {
                System.out.println("Opção de médico inválida.");
            }
        } catch (NumberFormatException e) {
            System.out.println("Entrada inválida. Por favor, digite um número.");
        }
    }
}


enum Prioridade {
    VERMELHO(1, "Emergência (atendimento imediato)"),
    AMARELO(2, "Urgência (atendimento em até 20 minutos)"),
    VERDE(3, "Pouco urgente (atendimento em até 2 horas)"),
    AZUL(4, "Não urgente (atendimento em até 3 horas)");

    private final int codigo;
    private final String descricao;

    Prioridade(int codigo, String descricao) {
        this.codigo = codigo;
        this.descricao = descricao;
    }

    public int getCodigo() {
        return codigo;
    }

    public String getDescricao() {
        return descricao;
    }
}


enum StatusPaciente {
    AGUARDANDO,
    ATENDIDO;
}


class Medico {
    private final int id;
    private final String nome;
    private final String especialidade;

    public Medico(int id, String nome, String especialidade) {
        this.id = id;
        this.nome = nome;
        this.especialidade = especialidade;
    }

    public int getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    @Override
    public String toString() {
        return "Dr(a). " + nome + " (" + especialidade + ")";
    }
}


class Paciente {
    private final int id;
    private final String nome;
    private final LocalDateTime horarioChegada;
    private final Prioridade prioridade;
    
    private LocalDateTime horarioAtendimento;
    private StatusPaciente status;
    private Medico medicoResponsavel;

    public Paciente(int id, String nome, Prioridade prioridade) {
        this.id = id;
        this.nome = nome;
        this.prioridade = prioridade;
        this.horarioChegada = LocalDateTime.now();
        this.status = StatusPaciente.AGUARDANDO;
        this.horarioAtendimento = null;
        this.medicoResponsavel = null;
    }

    public int getId() { return id; }
    public String getNome() { return nome; }
    public Prioridade getPrioridade() { return prioridade; }
    public StatusPaciente getStatus() { return status; }
    public Medico getMedicoResponsavel() { return medicoResponsavel; }
    
    public void setHorarioAtendimento(LocalDateTime horarioAtendimento) { this.horarioAtendimento = horarioAtendimento; }
    public void setStatus(StatusPaciente status) { this.status = status; }
    public void setMedicoResponsavel(Medico medicoResponsavel) { this.medicoResponsavel = medicoResponsavel; }

    @Override
    public String toString() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("HH:mm:ss");
        String infoAtendimento = "";
        if (status == StatusPaciente.ATENDIDO) {
            infoAtendimento = String.format(
                ", Atendido por: %s, Horário Atend.: %s",
                medicoResponsavel.getNome(),
                horarioAtendimento.format(formatter)
            );
        }

        return String.format(
            "ID: %02d | Nome: %-15s | Prioridade: %-7s | Chegada: %s | Status: %s%s",
            id,
            nome,
            prioridade.name(),
            horarioChegada.format(formatter),
            status,
            infoAtendimento
        );
    }
}


class PacienteComparator implements Comparator<Paciente> {
    @Override
    public int compare(Paciente p1, Paciente p2) {
        return Integer.compare(p1.getPrioridade().getCodigo(), p2.getPrioridade().getCodigo());
    }
}


class FilaAtendimento {
    private final PriorityQueue<Paciente> filaDePacientes;
    private final List<Paciente> pacientesAtendidos;
    private final List<Medico> medicos;
    private final AtomicInteger contadorIdPaciente = new AtomicInteger(1);

    public FilaAtendimento() {
        this.filaDePacientes = new PriorityQueue<>(new PacienteComparator());
        this.pacientesAtendidos = new ArrayList<>();
        this.medicos = new ArrayList<>();
        inicializarMedicos();
    }

    private void inicializarMedicos() {
        medicos.add(new Medico(1, "Carlos", "Clínico Geral"));
        medicos.add(new Medico(2, "Ana", "Cardiologista"));
        medicos.add(new Medico(3, "Beatriz", "Ortopedista"));
    }
    
    public List<Medico> getMedicos() {
        return this.medicos;
    }

    public void adicionarPaciente(String nome, Prioridade prioridade) {
        Paciente novoPaciente = new Paciente(contadorIdPaciente.getAndIncrement(), nome, prioridade);
        filaDePacientes.add(novoPaciente);
        System.out.println("\n[SUCESSO] Paciente '" + nome + "' adicionado à fila com prioridade " + prioridade.name() + ".");
    }

    public Paciente chamarProximoPaciente(Medico medico) {
        if (filaDePacientes.isEmpty()) {
            return null;
        }
        Paciente proximoPaciente = filaDePacientes.poll();
        proximoPaciente.setStatus(StatusPaciente.ATENDIDO);
        proximoPaciente.setHorarioAtendimento(LocalDateTime.now());
        proximoPaciente.setMedicoResponsavel(medico);
        pacientesAtendidos.add(proximoPaciente);
        return proximoPaciente;
    }

    public void mostrarFilaDeEspera() {
        if (filaDePacientes.isEmpty()) {
            System.out.println("\nFila de espera está vazia.");
            return;
        }
        System.out.println("\n--- Fila de Espera Atual ---");
        List<Paciente> listaOrdenada = new ArrayList<>(filaDePacientes);
        listaOrdenada.sort(new PacienteComparator());
        listaOrdenada.forEach(System.out::println);
        System.out.println("----------------------------");
    }

    public void mostrarHistoricoDeAtendidos() {
        if (pacientesAtendidos.isEmpty()) {
            System.out.println("\nNenhum paciente foi atendido ainda.");
            return;
        }
        System.out.println("\n--- Histórico de Pacientes Atendidos ---");
        pacientesAtendidos.forEach(System.out::println);
        System.out.println("----------------------------------------");
    }

    public void carregarFilaInicial() {
        System.out.println("Carregando sistema com 20 pacientes iniciais...");
        String[] nomes = {"João", "Maria", "Pedro", "Sofia", "Lucas", "Laura", "Mateus", "Julia", "Miguel", "Alice"};
        Random random = new Random();
        Prioridade[] prioridades = Prioridade.values();

        for (int i = 0; i < 20; i++) {
            String nome = nomes[random.nextInt(nomes.length)] + " Silva";
            Prioridade p = prioridades[random.nextInt(prioridades.length)];
            filaDePacientes.add(new Paciente(contadorIdPaciente.getAndIncrement(), nome, p));
        }
    }
}