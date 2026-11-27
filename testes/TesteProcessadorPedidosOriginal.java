public class TesteProcessadorPedidosOriginal {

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

        System.out.println("=== TESTES DO CODIGO ORIGINAL ===");

        testarCalcularAcrescimo();
        testarProcessar();
        testarEstadoAnterior();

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

        // CT01 - Pagamento PIX
        verificar("CT01 - PIX sem acrescimo",
                comparar(0, pedido.calcularAcrescimo("PIX", 100, 1)));

        // CT02 - Credito parcelado
        verificar("CT02 - Credito com acrescimo de 8%",
                comparar(8, pedido.calcularAcrescimo("CREDITO", 100, 2)));

        // CT03 - Credito em uma parcela
        verificar("CT03 - Credito com acrescimo de 3%",
                comparar(3, pedido.calcularAcrescimo("CREDITO", 100, 1)));

        // CT04 - Pagamento desconhecido
        verificar("CT04 - Pagamento desconhecido sem acrescimo",
                comparar(0, pedido.calcularAcrescimo("DINHEIRO", 100, 1)));

        // CT05 - Pagamento nulo
        boolean excecaoLancada = false;

        try {
            pedido.calcularAcrescimo(null, 100, 1);
        } catch (NullPointerException e) {
            excecaoLancada = true;
        }

        verificar("CT05 - Pagamento nulo gera excecao",
                excecaoLancada);
    }

    private static void testarProcessar() {

        System.out.println("\n--- Metodo processar ---");

        // CT06 - Vetor vazio
        testarPedido("CT06 - Vetor vazio",
                new double[]{}, "PIX", false, 1, true, 0);

        // CT07 - Preco positivo
        testarPedido("CT07 - Preco positivo",
                new double[]{50}, "PIX", false, 1, true, 50);

        // CT08 - Preco negativo
        testarPedido("CT08 - Preco negativo ignorado",
                new double[]{-50}, "PIX", false, 1, true, 0);

        // CT09 - Cliente VIP sem desconto
        testarPedido("CT09 - VIP com subtotal igual a 100",
                new double[]{100}, "PIX", true, 1, true, 100);

        // CT10 - Cliente VIP com desconto
        testarPedido("CT10 - VIP com desconto de 10%",
                new double[]{200}, "PIX", true, 1, true, 180);

        // CT11 - Vetor nulo
        testarPedido("CT11 - Vetor nulo",
                null, "PIX", false, 1, false, 0);

        // CT12 - Pagamento nulo
        testarPedido("CT12 - Pagamento nulo",
                new double[]{}, null, false, 1, false, 0);

        // CT13 - Quantidade invalida de parcelas
        testarPedido("CT13 - Credito com zero parcelas",
                new double[]{100}, "CREDITO", false, 0, true, 103);

        // CT14 - Pagamento invalido
        testarPedido("CT14 - Pagamento invalido aceito",
                new double[]{100}, "INVALIDO", false, 1, true, 100);

        // CT16 - Desconto VIP e acrescimo
        testarPedido("CT16 - VIP com credito parcelado",
                new double[]{200}, "CREDITO", true, 2, true, 194.40);

        // CT17 - Multiplas iteracoes do laco
        testarPedido("CT17 - Multiplos produtos",
                new double[]{20, 30, 50}, "PIX", false, 1, true, 100);

        // CT18 - Precos positivos e negativos
        testarPedido("CT18 - Precos positivos e negativos",
                new double[]{50, -20, 30}, "PIX", false, 1, true, 80);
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

        // Primeiro pedido valido
        boolean primeiroResultado = pedido.processar(
                new double[]{100}, "PIX", false, 1);

        // Segundo pedido invalido
        boolean segundoResultado = pedido.processar(
                null, "PIX", false, 1);

        double totalObtido = pedido.getUltimoTotal();

        System.out.println("Primeiro pedido: " + primeiroResultado);
        System.out.println("Segundo pedido: " + segundoResultado);
        System.out.println("Total preservado: " + totalObtido);

        // CT15 - Reproducao do problema de estado anterior
        verificar("CT15 - Estado anterior preservado",
                primeiroResultado
                        && segundoResultado
                        && comparar(100, totalObtido));
    }
}