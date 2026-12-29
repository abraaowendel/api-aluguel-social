package com.api.aluguelsocial.documentos;

import com.api.aluguelsocial.models.entities.Recibo;
import com.api.aluguelsocial.models.enums.Bairro;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.UUID;

public record DadosReciboDocumento(UUID id, Long beneficiarioId, String nome, String cpf,
        String logradouro, String numero, String bairro, String banco, String agencia,
        String conta, BigDecimal valor, YearMonth referencia) {

    public static DadosReciboDocumento from(Recibo recibo) {
        var b = recibo.getBeneficiario();
        var e = b.getEndereco();
        var d = b.getDadosBancarios();
        String bairro = e == null || e.getBairro() == null ? "" :
                e.getBairro() == Bairro.CENTRO ? "Centro" : "Zona Rural";
        return new DadosReciboDocumento(recibo.getId(), b.getId(), b.getNomeCompleto(), b.getCpf(),
                e == null ? "" : e.getLogradouro(), e == null ? "" : e.getNumero(), bairro,
                d == null ? "" : d.getBanco(), d == null ? "" : d.getAgencia(),
                d == null ? "" : d.getNumeroConta(), recibo.getValor(), recibo.getReferencia());
    }

    public String enderecoCompleto() {
        return texto(logradouro) + ", " + (numero == null || numero.isBlank() ? "S/N" : numero)
                + " - " + texto(bairro);
    }

    private static String texto(String valor) {
        return valor == null ? "" : valor;
    }
}
