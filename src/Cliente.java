import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;

public class Cliente {

    public static void main(String[] args) {

        String host = CREDENTIALS.HOSTNAME;
        int porta = Integer.parseInt(CREDENTIALS.PORTA);

        try (
            Socket socket = new Socket(host, porta);

            BufferedReader entradaServidor = new BufferedReader(new InputStreamReader(socket.getInputStream()));

            PrintWriter saidaServidor = new PrintWriter(socket.getOutputStream(), true);

            BufferedReader teclado = new BufferedReader(new InputStreamReader(System.in))
        ) {

            System.out.println("Conectado ao servidor!");

            Thread receber = new Thread(() -> {
                try
                {
                    String linha;

                    do
                    {
                        linha = entradaServidor.readLine();
                        if(linha != null)
                            System.out.println(linha);

                    } while(linha != null);
                }
                catch (Exception e) {
                    System.out.println("Conexão encerrada.");
                }
            });

            Thread enviar = new Thread(() -> {
                try
                {
                    String linha;

                    while (!socket.isClosed())
                    {
                        linha = teclado.readLine();
                        if(linha != null)
                        {
                            saidaServidor.println(linha);

                            if ("logout".equalsIgnoreCase(linha.trim()))
                                socket.close();
                        }
                    }
                }
                catch (Exception e) {
                    System.out.println("Conexão encerrada.");
                }
            });

            receber.start();
            enviar.start();

            receber.join();
            enviar.join();

        }
        catch (Exception e) {
            e.printStackTrace();
        }
    }

}
