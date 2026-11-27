public class TesteProcessadorPedidosRevisado {

    private static int aprovados = 0;
    private static int reprovados = 0;

    private static void verificar(String nome, boolean condicao) {
        if (condicao) {
            System.out.println("[PASSOU] " + nome);
            aprovados++;
        } else {
            System.out.println("[FALHOU] " + nome);
            reprovados++;
        }
    }

    private static boolean comparar(double esperado, double obtido) {
        return Math.abs(esperado - obtido) < 0.0001;
    }

    public static void main(String[] args) {

        System.out.println("=== TESTES DO CODIGO REVISADO ===");

        testarCalcularAcrescimo();
        testarProcessar();
        testarEstadoAnterior();
        testarValidacoesAdicionais();

        System.out.println("\n=== RESULTADO FINAL ===");
        System.out.println("Total de testes: " + (aprovados + reprovados));
        System.out.println("Testes aprovados: " + aprovados);
        System.out.println("Testes reprovados: " + reprovados);

        if (reprovados > 0) {
            System.exit(1);
        }
    }

    private static void testarCalcularAcrescimo() {

        System.out.println("\n--- Metodo calcularAcrescimo ---");

        ProcessadorPedidos pedido = new ProcessadorPedidos();

        verificar("CT01 - PIX sem acrescimo",
                comparar(0, pedido.calcularAcrescimo("PIX", 100, 1)));

        verificar("CT02 - Credito com acrescimo de 8%",
                comparar(8, pedido.calcularAcrescimo("CREDITO", 100, 2)));

        verificar("CT03 - Credito com acrescimo de 3%",
                comparar(3, pedido.calcularAcrescimo("CREDITO", 100, 1)));

        verificarExcecao("CT04 - Pagamento desconhecido rejeitado",
                () -> pedido.calcularAcrescimo("DINHEIRO", 100, 1));

        verificarExcecao("CT05 - Pagamento nulo rejeitado",
                () -> pedido.calcularAcrescimo(null, 100, 1));
    }

    private static void testarProcessar() {

        System.out.println("\n--- Metodo processar ---");

        testarPedido("CT06 - Vetor vazio rejeitado",
                new double[]{}, "PIX", false, 1, false, 0);

        testarPedido("CT07 - Preco positivo",
                new double[]{50}, "PIX", false, 1, true, 50);

        testarPedido("CT08 - Preco negativo rejeitado",
                new double[]{-50}, "PIX", false, 1, false, 0);

        testarPedido("CT09 - VIP com subtotal igual a 100",
                new double[]{100}, "PIX", true, 1, true, 100);

        testarPedido("CT10 - VIP com desconto de 10%",
                new double[]{200}, "PIX", true, 1, true, 180);

        testarPedido("CT11 - Vetor nulo rejeitado",
                null, "PIX", false, 1, false, 0);

        testarPedido("CT12 - Pagamento nulo rejeitado",
                new double[]{}, null, false, 1, false, 0);

        testarPedido("CT13 - Credito com zero parcelas rejeitado",
                new double[]{100}, "CREDITO", false, 0, false, 0);

        testarPedido("CT14 - Pagamento invalido rejeitado",
                new double[]{100}, "INVALIDO", false, 1, false, 0);

        testarPedido("CT16 - VIP com credito parcelado",
                new double[]{200}, "CREDITO", true, 2, true, 194.40);

        testarPedido("CT17 - Multiplos produtos",
                new double[]{20, 30, 50}, "PIX", false, 1, true, 100);

        testarPedido("CT18 - Precos positivos e negativos rejeitados",
                new double[]{50, -20, 30}, "PIX", false, 1, false, 0);
    }

    private static void testarPedido(
            String nome,
            double[] precos,
            String pagamento,
            boolean vip,
            int parcelas,
            boolean aprovacaoEsperada,
            double totalEsperado) {

        ProcessadorPedidos pedido = new ProcessadorPedidos();

        boolean resultado = pedido.processar(
                precos, pagamento, vip, parcelas);

        double totalObtido = pedido.getUltimoTotal();

        System.out.printf(
                "Esperado: aprovacao=%b, total=%.2f | " +
                        "Obtido: aprovacao=%b, total=%.2f%n",
                aprovacaoEsperada, totalEsperado,
                resultado, totalObtido);

        verificar(nome,
                resultado == aprovacaoEsperada
                        && comparar(totalEsperado, totalObtido));
    }

    private static void testarEstadoAnterior() {

        System.out.println("\n--- Teste de estado anterior ---");

        ProcessadorPedidos pedido = new ProcessadorPedidos();

        boolean primeiroResultado = pedido.processar(
                new double[]{100}, "PIX", false, 1);

        boolean segundoResultado = pedido.processar(
                null, "PIX", false, 1);

        double totalObtido = pedido.getUltimoTotal();

        System.out.println("Primeiro pedido: " + primeiroResultado);
        System.out.println("Segundo pedido: " + segundoResultado);
        System.out.println("Total apos rejeicao: " + totalObtido);

        verificar("CT15 - Estado anterior reinicializado",
                primeiroResultado
                        && !segundoResultado
                        && comparar(0, totalObtido));
    }

    private static void verificarExcecao(
            String nome, Runnable operacao) {

        boolean excecaoLancada = false;

        try {
            operacao.run();
        } catch (IllegalArgumentException e) {
            excecaoLancada = true;
            System.out.println("Excecao esperada: " + e.getMessage());
        }

        verificar(nome, excecaoLancada);
    }

    private static void testarValidacoesAdicionais() {

        System.out.println("\n--- Validacoes adicionais ---");

        testarPedido("CT19 - Preco infinito rejeitado",
                new double[]{Double.POSITIVE_INFINITY},
                "PIX", false, 1, false, 0);

        testarPedido("CT20 - Preco NaN rejeitado",
                new double[]{Double.NaN},
                "PIX", false, 1, false, 0);

        testarPedido("CT21 - PIX parcelado rejeitado",
                new double[]{100}, "PIX", false, 2, false, 0);

        testarPedido("CT22 - Parcelas negativas rejeitadas",
                new double[]{100}, "CREDITO", false, -1, false, 0);

        testarPedido("CT23 - Precisao monetaria",
                new double[]{0.10, 0.20},
                "PIX", false, 1, true, 0.30);

        ProcessadorPedidos pedido = new ProcessadorPedidos();

        verificarExcecao("CT24 - Subtotal negativo rejeitado",
                () -> pedido.calcularAcrescimo("CREDITO", -100, 1));
    }
}