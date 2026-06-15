package io.github.matheus85.agenticanalytics.config;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import io.github.matheus85.agenticanalytics.entity.Atendente;
import io.github.matheus85.agenticanalytics.entity.Canal;
import io.github.matheus85.agenticanalytics.entity.Categoria;
import io.github.matheus85.agenticanalytics.entity.Chamado;
import io.github.matheus85.agenticanalytics.entity.Equipe;
import io.github.matheus85.agenticanalytics.entity.Prioridade;
import io.github.matheus85.agenticanalytics.entity.Senioridade;
import io.github.matheus85.agenticanalytics.entity.Status;
import io.github.matheus85.agenticanalytics.repository.AtendenteRepository;
import io.github.matheus85.agenticanalytics.repository.CategoriaRepository;
import io.github.matheus85.agenticanalytics.repository.ChamadoRepository;
import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class DataLoader implements CommandLineRunner {

    private final AtendenteRepository atendenteRepository;
    private final CategoriaRepository categoriaRepository;
    private final ChamadoRepository chamadoRepository;

    @Override
    public void run(String... args) throws Exception {

        if (chamadoRepository.count() > 0) {
            return;
        }

        List<Categoria> categorias = categoriaRepository.saveAll(List.of(
                addCategoria("Login/Acesso"),
                addCategoria("Faturamento"),
                addCategoria("Bug"),
                addCategoria("Dúvida"),
                addCategoria("Performance")
        ));

        List<Atendente> atendentes = atendenteRepository.saveAll(List.of(
                addAtendente("Ana Souza", Equipe.N1, Senioridade.JUNIOR),
                addAtendente("Bruno Lima", Equipe.N1, Senioridade.JUNIOR),
                addAtendente("Carla Dias", Equipe.N2, Senioridade.PLENO),
                addAtendente("Diego Reis", Equipe.N2, Senioridade.PLENO),
                addAtendente("Eva Martins", Equipe.N2, Senioridade.SENIOR),
                addAtendente("Matheus Marques", Equipe.INFRA, Senioridade.SENIOR)
        ));

        Status[] statusValues = Status.values();
        Prioridade[] prioridadeValues = Prioridade.values();
        Canal[] canalValues = Canal.values();
        Random random = new Random(42);

        List<Chamado> chamados = new ArrayList<>();
        for (int i = 0; i < 40; i++) {
            Chamado chamado = new Chamado();
            chamado.setTitulo("Chamado #" + (i + 1));
            chamado.setDescricao("Descrição do chamado " + (i + 1));

            chamado.setCanal(canalValues[random.nextInt(canalValues.length)]);
            chamado.setPrioridade(prioridadeValues[random.nextInt(prioridadeValues.length)]);
            
            chamado.setCategoria(categorias.get(random.nextInt(categorias.size())));
            chamado.setAtendente(atendentes.get(random.nextInt(atendentes.size())));

            LocalDateTime criadoEm = LocalDateTime.now().minusDays(random.nextInt(180)).minusHours(random.nextInt(24));
            chamado.setCriadoEm(criadoEm);

            Status status = statusValues[random.nextInt(statusValues.length)];
            chamado.setStatus(status);
            if (status == Status.RESOLVIDO || status == Status.FECHADO) {
                chamado.setResolvidoEm(criadoEm.plusHours(1 + random.nextInt(72)));
            }

            chamados.add(chamado);
        }
        chamadoRepository.saveAll(chamados);

        System.out.println(">> Seed concluído: " + chamados.size() + " chamados, " + categorias.size() + " categorias, " + atendentes.size() + " atendentes.");
    }

    private Categoria addCategoria(String nome) {
        Categoria categoria = new Categoria();
        categoria.setNome(nome);
        return categoria;
    }

    private Atendente addAtendente(String nome, Equipe equipe, Senioridade senioridade) {
        Atendente atendente = new Atendente();
        atendente.setNome(nome);
        atendente.setEquipe(equipe);
        atendente.setSenioridade(senioridade);
        return atendente;
    }
}
