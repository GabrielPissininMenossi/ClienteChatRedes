import java.io.BufferedReader;
import java.io.DataOutputStream;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.concurrent.atomic.AtomicBoolean;

public class Cliente {
    public static void main(String[] args) {
        final String host = CREDENTIALS.HOSTNAME;
        final int porta = Integer.parseInt(CREDENTIALS.PORTA);

        AtomicBoolean rodando = new AtomicBoolean(true);

        try (Socket socket = new Socket(host, porta);
             BufferedReader entradaServidor = new BufferedReader(
                     new InputStreamReader(socket.getInputStream()));
             PrintWriter saidaServidor = new PrintWriter(socket.getOutputStream(), true);
             BufferedReader teclado = new BufferedReader(
                     new InputStreamReader(System.in))) {

            System.out.println("Conectado ao servidor em " + host + ":" + porta);
            System.out.println("Digite os comandos no terminal.");

            Thread threadReceber = new Thread(() -> {
                try {
                    String linha;
                    while (rodando.get() && (linha = entradaServidor.readLine()) != null) {
                        System.out.println(linha);
                        System.out.print("> ");
                    }
                } catch (Exception e) {
                    if (rodando.get()) {
                        System.out.println("\n[ERRO AO RECEBER] " + e.getMessage());
                    }
                } finally {
                    rodando.set(false);
                }
            }, "cliente-receiver");

            Thread threadEnviar = new Thread(() -> {
                try {
                    String linha;
                    while (rodando.get() && (linha = teclado.readLine()) != null) {
                        saidaServidor.println(linha);

                        if ("logout".equalsIgnoreCase(linha.trim())) {
                            rodando.set(false);
                            break;
                        }

                        System.out.print("> ");
                    }
                } catch (Exception e) {
                    if (rodando.get()) {
                        System.out.println("\n[ERRO AO ENVIAR] " + e.getMessage());
                    }
                } finally {
                    rodando.set(false);
                    try {
                        socket.close();
                    } catch (Exception ignored) {
                    }
                }
            }, "cliente-sender");

            threadReceber.start();
            threadEnviar.start();

            threadReceber.join();
            threadEnviar.join();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
