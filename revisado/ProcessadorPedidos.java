import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Responsável pelo processamento de pedidos, cálculo de
 * descontos, acréscimos e validação dos dados de entrada.
 */
public class ProcessadorPedidos {

    private static final BigDecimal TAXA_CREDITO_PARCELADO =
            new BigDecimal("0.08");

    private static final BigDecimal TAXA_CREDITO_AVISTA =
            new BigDecimal("0.03");

    private static final BigDecimal DESCONTO_VIP =
            new BigDecimal("0.10");

    private static final BigDecimal LIMITE_DESCONTO =
            new BigDecimal("100.00");

    private double ultimoTotal = 0;
    private boolean aprovado = false;

    /**
     * Valida a forma de pagamento e a quantidade de parcelas.
     *
     * @param pagamento forma de pagamento
     * @param parcelas quantidade de parcelas
     * @throws IllegalArgumentException se o pagamento for inválido
     */
    private void validarPagamento(String pagamento, int parcelas) {

        if (!"PIX".equals(pagamento)
                && !"CREDITO".equals(pagamento)) {
            throw new IllegalArgumentException(
                    "Forma de pagamento invalida.");
        }

        if (parcelas < 1) {
            throw new IllegalArgumentException(
                    "Quantidade de parcelas invalida.");
        }

        if ("PIX".equals(pagamento) && parcelas != 1) {
            throw new IllegalArgumentException(
                    "Pagamento PIX deve ser realizado em uma parcela.");
        }
    }

    /**
     * Calcula o acréscimo utilizando BigDecimal para
     * melhorar a precisão dos cálculos monetários.
     *
     * @param pagamento forma de pagamento
     * @param subtotal valor antes do acréscimo
     * @param parcelas quantidade de parcelas
     * @return valor do acréscimo
     */
    private BigDecimal calcularAcrescimoDecimal(
            String pagamento, BigDecimal subtotal, int parcelas) {

        if ("PIX".equals(pagamento)) {
            return BigDecimal.ZERO;
        }

        if (parcelas > 1) {
            return subtotal.multiply(TAXA_CREDITO_PARCELADO);
        }

        return subtotal.multiply(TAXA_CREDITO_AVISTA);
    }

    /**
     * Calcula o acréscimo conforme a forma de pagamento.
     * PIX não possui acréscimo, crédito à vista possui
     * acréscimo de 3% e crédito parcelado possui 8%.
     *
     * @param pagamento forma de pagamento
     * @param subtotal valor antes do acréscimo
     * @param parcelas quantidade de parcelas
     * @return valor do acréscimo calculado
     * @throws IllegalArgumentException se os dados forem inválidos
     */
    public double calcularAcrescimo(
            String pagamento, double subtotal, int parcelas) {

        validarPagamento(pagamento, parcelas);

        if (!Double.isFinite(subtotal) || subtotal < 0) {
            throw new IllegalArgumentException(
                    "Subtotal invalido.");
        }

        return calcularAcrescimoDecimal(
                pagamento, BigDecimal.valueOf(subtotal), parcelas)
                .setScale(2, RoundingMode.HALF_UP)
                .doubleValue();
    }

    /**
     * Valida e processa um pedido.
     * Clientes VIP recebem 10% de desconto quando
     * o subtotal é superior a R$ 100,00.
     * O acréscimo é calculado após a aplicação do desconto.
     *
     * @param precos valores dos produtos
     * @param pagamento forma de pagamento
     * @param vip indica se o cliente é VIP
     * @param parcelas quantidade de parcelas
     * @return true se aprovado ou false se rejeitado
     */
    public boolean processar(
            double[] precos, String pagamento,
            boolean vip, int parcelas) {

        // Reinicializa o estado a cada novo pedido.
        ultimoTotal = 0;
        aprovado = false;

        try {
            validarPagamento(pagamento, parcelas);

            // Valida a existência de produtos no pedido.
            if (precos == null || precos.length == 0) {
                throw new IllegalArgumentException(
                        "O pedido deve conter produtos.");
            }

            BigDecimal subtotal = BigDecimal.ZERO;

            // Valida os preços e calcula o subtotal.
            for (double preco : precos) {

                if (!Double.isFinite(preco) || preco < 0) {
                    throw new IllegalArgumentException(
                            "Preco invalido.");
                }

                subtotal = subtotal.add(
                        BigDecimal.valueOf(preco));
            }

            // Aplica desconto de 10% para clientes VIP
            // quando o subtotal for superior a R$ 100,00.
            if (vip && subtotal.compareTo(LIMITE_DESCONTO) > 0) {
                subtotal = subtotal.subtract(
                        subtotal.multiply(DESCONTO_VIP));
            }

            // Calcula o acréscimo após o desconto.
            BigDecimal acrescimo = calcularAcrescimoDecimal(
                    pagamento, subtotal, parcelas);

            // Arredonda o total para duas casas decimais.
            BigDecimal total = subtotal.add(acrescimo)
                    .setScale(2, RoundingMode.HALF_UP);

            double valorFinal = total.doubleValue();

            if (!Double.isFinite(valorFinal)) {
                throw new IllegalArgumentException(
                        "Valor total invalido.");
            }

            // Atualiza o estado somente após a validação.
            ultimoTotal = valorFinal;
            aprovado = true;

        } catch (IllegalArgumentException e) {
            // Informa o motivo da rejeição do pedido.
            System.err.println(
                    "Pedido rejeitado: " + e.getMessage());
        }

        return aprovado;
    }

    /**
     * Retorna o valor total do último processamento.
     *
     * @return valor total ou zero em caso de rejeição
     */
    public double getUltimoTotal() {
        return ultimoTotal;
    }
}