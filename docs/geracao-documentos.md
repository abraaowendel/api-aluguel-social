# Geração de documentos

As rotas usam os recibos já cadastrados na competência informada em `yyyy-MM`.
Elas não criam recibos no banco. Os dados cadastrais vêm do beneficiário atual
e o valor vem do recibo gravado.

## Recibos

```http
GET /api/documentos/recibos?referencia=2026-03&formato=pdf
GET /api/documentos/recibos?referencia=2026-03&formato=docx
GET /api/documentos/recibos/beneficiario/1?referencia=2026-03&formato=pdf
GET /api/documentos/recibos/beneficiario/1?referencia=2026-03&formato=docx
```

O lote é um único arquivo, com quebra de página entre os recibos no Word e
uma página por recibo no PDF. A ordem é alfabética. O formato padrão é PDF.
Sem recibos na competência, a rota de lote retorna 404. O recibo individual
também retorna 404 quando não existe para a combinação de beneficiário e mês.

O DOCX usa `src/main/resources/modelos/recibo.docx`. O PDF é exportado desse
mesmo DOCX preenchido pelo Microsoft Word. Assim, o modelo, os textos e a
formatação são compartilhados. A exportação requer Windows e Microsoft Word
instalado e configurado para o usuário que executa a aplicação.

## Lista de beneficiários

```http
GET /api/documentos/lista?referencia=2026-03&formato=xlsx
GET /api/documentos/lista?referencia=2026-03&formato=pdf
```

A lista inclui os beneficiários com recibo naquela competência, em ordem
alfabética. O Excel usa `src/main/resources/modelos/lista.xlsx`. O PDF é
exportado dessa mesma planilha preenchida pelo Microsoft Excel. A exportação
requer Windows e Excel instalado e configurado para o usuário da aplicação.
O formato padrão é XLSX. A área de impressão inclui os dados e ajusta a largura
para uma página, repetindo o cabeçalho nas páginas seguintes.
As colunas do modelo são posição na lista, nome completo, CPF, logradouro,
número e bairro. Número ausente é exibido como S/N.

## Componentes

- `ConsultaDocumentosService` consulta e ordena os dados por competência.
- `ReciboWordGenerator` preenche os marcadores do modelo usando Apache POI.
- `ReciboPdfGenerator` gera o DOCX e o exporta com `WordPdfConverter`.
- `ListaGenerator` preenche a planilha com POI e a exporta com `ExcelPdfConverter`.
- `DocumentoService` seleciona o formato e `DocumentoController` entrega o download.

Os testes dos geradores podem ser executados com
`mvn -Dtest=GeradoresDocumentoTest test`.
Para testar também a exportação com Word e Excel, execute
`mvn -Dtest=GeradoresDocumentoTest -DtestarWordPdf=true -DtestarExcelPdf=true test`.
O PDFBox permanece apenas nos testes para leitura dos PDFs.
