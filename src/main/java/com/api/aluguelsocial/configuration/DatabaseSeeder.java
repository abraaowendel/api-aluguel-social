package com.api.aluguelsocial.configuration;

import com.api.aluguelsocial.models.entities.Beneficiario;
import com.api.aluguelsocial.models.entities.DadosBancarios;
import com.api.aluguelsocial.models.entities.Endereco;
import com.api.aluguelsocial.models.entities.Recibo;
import com.api.aluguelsocial.models.enums.Bairro;
import com.api.aluguelsocial.models.enums.Status;
import com.api.aluguelsocial.repositories.BeneficiarioRepository;
import com.api.aluguelsocial.repositories.ReciboRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;

@Profile({"dev", "test"})
@Configuration
@RequiredArgsConstructor
@Slf4j
public class DatabaseSeeder implements CommandLineRunner {

    private final BeneficiarioRepository beneficiarioRepository;
    private final ReciboRepository reciboRepository;

    @Override
    @Transactional
    public void run(String... args) {

        if (beneficiarioRepository.count() > 0) {
            log.info("Banco de dados já possui beneficiários. Seeder ignorado.");
            return;
        }

        LocalDate hoje = LocalDate.now();

        List<Beneficiario> beneficiarios = criarBeneficiarios(hoje);

        beneficiarioRepository.saveAll(beneficiarios);

        List<Recibo> recibos = gerarRecibos(beneficiarios, hoje);

        reciboRepository.saveAll(recibos);

        log.info("{} beneficiários cadastrados.", beneficiarios.size());
        log.info("{} recibos gerados.", recibos.size());
    }

    private List<Beneficiario> criarBeneficiarios(LocalDate hoje) {

        return List.of(
                new Beneficiario(
                        null,
                        "Maria Aparecida da Silva",
                        "123.456.789-01",
                        "(82) 99911-2233",
                        new BigDecimal("500.00"),
                        new Endereco("Rua Santa Teresinha", "215", Bairro.CENTRO),
                        new DadosBancarios("Caixa Econômica", "1042", "00012345-6"),
                        Status.ATIVO,
                        hoje.minusMonths(5),
                        hoje.minusMonths(5)
                ),

                new Beneficiario(
                        null,
                        "José Carlos dos Santos",
                        "234.567.890-12",
                        "(82) 99922-3344",
                        new BigDecimal("450.00"),
                        new Endereco("Rua São Pedro", "120", Bairro.CENTRO),
                        new DadosBancarios("Caixa Econômica", "1042", "00023456-7"),
                        Status.ATIVO,
                        hoje.minusMonths(4),
                        hoje.minusMonths(4)
                ),

                new Beneficiario(
                        null,
                        "Ana Maria Oliveira",
                        "345.678.901-23",
                        "(82) 99933-4455",
                        new BigDecimal("450.00"),
                        new Endereco("Rua da Paz", "85", Bairro.ZONA_RURAL),
                        new DadosBancarios("Banco do Brasil", "1234", "12345-6"),
                        Status.ATIVO,
                        hoje.minusMonths(3),
                        hoje.minusMonths(3)
                ),

                new Beneficiario(
                        null,
                        "Antônio Ferreira Lima",
                        "456.789.012-34",
                        "(82) 99944-5566",
                        new BigDecimal("500.00"),
                        new Endereco("Rua Nova", "310", Bairro.CENTRO),
                        new DadosBancarios("Caixa Econômica", "1042", "00034567-8"),
                        Status.ATIVO,
                        hoje.minusMonths(6),
                        hoje.minusMonths(6)
                ),

                new Beneficiario(
                        null,
                        "Francisca Gomes da Silva",
                        "567.890.123-45",
                        "(82) 99955-6677",
                        new BigDecimal("450.00"),
                        new Endereco("Rua do Comércio", "42", Bairro.ZONA_RURAL),
                        new DadosBancarios("Banco do Brasil", "1234", "23456-7"),
                        Status.ATIVO,
                        hoje.minusMonths(2),
                        hoje.minusMonths(2)
                ),

                new Beneficiario(
                        null,
                        "Cícero José da Silva",
                        "678.901.234-56",
                        "(82) 99966-7788",
                        new BigDecimal("450.00"),
                        new Endereco("Rua Projetada", "150", Bairro.CENTRO),
                        new DadosBancarios("Caixa Econômica", "1042", "00045678-9"),
                        Status.ATIVO,
                        hoje.minusMonths(5),
                        hoje.minusMonths(5)
                ),

                new Beneficiario(
                        null,
                        "Quitéria Maria dos Santos",
                        "789.012.345-67",
                        "(82) 99977-8899",
                        new BigDecimal("500.00"),
                        new Endereco("Rua do Sol", "75", Bairro.ZONA_RURAL),
                        new DadosBancarios("Banco do Brasil", "1234", "34567-8"),
                        Status.ATIVO,
                        hoje.minusMonths(4),
                        hoje.minusMonths(4)
                ),

                new Beneficiario(
                        null,
                        "Severino Pereira da Silva",
                        "890.123.456-78",
                        "(82) 99988-9900",
                        new BigDecimal("450.00"),
                        new Endereco("Rua São José", "200", Bairro.CENTRO),
                        new DadosBancarios("Caixa Econômica", "1042", "00056789-0"),
                        Status.ATIVO,
                        hoje.minusMonths(3),
                        hoje.minusMonths(3)
                ),

                new Beneficiario(
                        null,
                        "Josefa Maria de Oliveira",
                        "901.234.567-89",
                        "(82) 99999-0011",
                        new BigDecimal("500.00"),
                        new Endereco("Rua da Matriz", "95", Bairro.ZONA_RURAL),
                        new DadosBancarios("Banco do Brasil", "1234", "45678-9"),
                        Status.ATIVO,
                        hoje.minusMonths(2),
                        hoje.minusMonths(2)
                ),

                new Beneficiario(
                        null,
                        "Manoel Francisco Lima",
                        "012.345.678-90",
                        "(82) 99900-1122",
                        new BigDecimal("450.00"),
                        new Endereco("Rua do Campo", "180", Bairro.CENTRO),
                        new DadosBancarios("Caixa Econômica", "1042", "00067890-1"),
                        Status.ATIVO,
                        hoje.minusMonths(6),
                        hoje.minusMonths(6)
                )
        );
    }

    private List<Recibo> gerarRecibos(
            List<Beneficiario> beneficiarios,
            LocalDate hoje
    ) {

        List<Recibo> recibos = new ArrayList<>();

        YearMonth mesAtual = YearMonth.from(hoje);

        for (Beneficiario beneficiario : beneficiarios) {

            YearMonth mesCadastro = YearMonth.from(beneficiario.getCriadoEm());

            while (!mesCadastro.isAfter(mesAtual)) {

                Recibo recibo = new Recibo();

                recibo.setBeneficiario(beneficiario);
                recibo.setValor(beneficiario.getValorAutorizado());
                recibo.setReferencia(mesCadastro);

                recibos.add(recibo);

                mesCadastro = mesCadastro.plusMonths(1);
            }
        }

        return recibos;
    }
}
