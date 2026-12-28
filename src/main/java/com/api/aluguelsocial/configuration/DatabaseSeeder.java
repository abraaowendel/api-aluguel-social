package com.api.aluguelsocial.configuration;

import com.api.aluguelsocial.models.entities.Beneficiario;
import com.api.aluguelsocial.models.entities.DadosBancarios;
import com.api.aluguelsocial.models.entities.Endereco;
import com.api.aluguelsocial.models.entities.Recibo;
import com.api.aluguelsocial.repositories.BeneficiarioRepository;
import com.api.aluguelsocial.repositories.ReciboRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Configuration;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Configuration
@RequiredArgsConstructor
public class DatabaseSeeder implements CommandLineRunner {

    private final BeneficiarioRepository beneficiarioRepository;
    private final ReciboRepository reciboRepository;

    @Override
    public void run(String... args) {
        if (beneficiarioRepository.count() > 0) {
            log.info("Banco já populado. Ignorando seed inicial.");
            return;
        }

        LocalDate hoje = LocalDate.now();

        List<Beneficiario> beneficiarios = List.of(
                new Beneficiario(null, "Maria Aparecida da Silva", "123.456.789-01", "(82) 99911-2233",
                        new Endereco("Rua Santa Teresinha", "215", "Centro"),
                        new DadosBancarios("Caixa Econômica", "1042", "00012345-6"),
                        hoje.minusMonths(5), hoje.minusMonths(5)),

                new Beneficiario(null, "José Carlos dos Santos", "234.567.890-12", "(82) 99822-3344",
                        new Endereco("Rua Muniz Falcão", "84", "Centro"),
                        new DadosBancarios("Banco do Brasil", "2310-8", "45678-9"),
                        hoje.minusMonths(4), hoje.minusMonths(4)),

                new Beneficiario(null, "Ana Paula Oliveira Lima", "345.678.901-23", "(82) 99633-4455",
                        new Endereco("Rua Boa Vista", "142", "Centro"),
                        new DadosBancarios("Caixa Econômica", "1042", "00098765-4"),
                        hoje.minusMonths(4), hoje.minusMonths(1)),

                new Beneficiario(null, "Antônio Ferreira da Conceição", "456.789.012-34", "(82) 99144-5566",
                        new Endereco("Rua do Comércio", "118", "Centro"),
                        new DadosBancarios("Bradesco", "0412", "112233-0"),
                        hoje.minusMonths(3), hoje.minusMonths(3)),

                new Beneficiario(null, "Francisca das Chagas Souza", "567.890.123-45", "(82) 98855-6677",
                        new Endereco("Rua Santo Antônio", "65", "Centro"),
                        new DadosBancarios("Caixa Econômica", "1042", "00054321-8"),
                        hoje.minusMonths(3), hoje.minusMonths(3)),

                new Beneficiario(null, "Cicero Pereira da Rocha", "678.901.234-56", "(82) 98766-7788",
                        new Endereco("Rua Manoel da Rocha Wanderley", "310", "Centro"),
                        new DadosBancarios("Nubank", "0001", "8877665-2"),
                        hoje.minusMonths(2), hoje.minusMonths(2)),

                new Beneficiario(null, "Quitéria Alves de Melo", "789.012.345-67", "(82) 99377-8899",
                        new Endereco("Rua Santa Teresinha", "402", "Centro"),
                        new DadosBancarios("Banco do Brasil", "2310-8", "99887-1"),
                        hoje.minusMonths(2), hoje.minusDays(10)),

                new Beneficiario(null, "Severino Ramos Barbosa", "890.123.456-78", "(82) 99488-9900",
                        new Endereco("Rua Boa Vista", "29", "Centro"),
                        new DadosBancarios("Caixa Econômica", "1042", "00077889-0"),
                        hoje.minusMonths(1), hoje.minusMonths(1)),

                new Beneficiario(null, "Josefa Cavalcante Neto", "901.234.567-89", "(82) 99599-0011",
                        new Endereco("Rua Muniz Falcão", "195", "Centro"),
                        new DadosBancarios("Santander", "3510", "01020304-5"),
                        hoje.minusDays(20), hoje.minusDays(20)),

                new Beneficiario(null, "Manoel Messias Tavares", "012.345.678-90", "(82) 98100-1122",
                        new Endereco("Rua Santo Antônio", "220", "Centro"),
                        new DadosBancarios("Caixa Econômica", "1042", "00033445-1"),
                        hoje.minusDays(5), hoje.minusDays(5))
        );

        List<Beneficiario> salvos = beneficiarioRepository.saveAll(beneficiarios);

        // Gera recibos mensais desde a data de cadastro (criadoEm) até o mês atual para cada beneficiário
        List<Recibo> recibos = new ArrayList<>();

        for (int i = 0; i < salvos.size(); i++) {
            Beneficiario b = salvos.get(i);
            LocalDate dataRecibo = LocalDate.now();
            double valorBeneficio = (i % 3 == 0) ? 500.00 : 450.00; // Varia entre R$ 450 e R$ 500

            while (!dataRecibo.isAfter(hoje)) {
                Recibo recibo = new Recibo();
                recibo.setBeneficiario(b);
                recibo.setValor(valorBeneficio);
                recibo.setReferencia(dataRecibo);
                recibos.add(recibo);

                dataRecibo = dataRecibo.plusMonths(1);
            }
        }

        reciboRepository.saveAll(recibos);

        log.info("Seed finalizado: {} beneficiários e {} recibos (UUID) gerados com sucesso.",
                salvos.size(), recibos.size());
    }
}
