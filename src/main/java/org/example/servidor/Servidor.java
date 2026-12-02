package org.example.servidor;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.Scanner;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Consumer;

/** Listener TCP compartilhado pela interface gráfica e pelo modo console. */
public class Servidor {
    private static volatile Consumer<String> LOGGER = System.out::println;
    public static void registrarLog(String mensagem) { LOGGER.accept(mensagem); }
    public static String sanitizar(String mensagem) {
        if (mensagem == null) return "";
        return mensagem.replaceAll("(?i)(\"(?:password|token)\"\\s*:\\s*\")[^\"]*(\")", "$1***$2");
    }
    public static final class Instancia implements AutoCloseable {
        private final ServerSocket server; private final AtomicBoolean rodando=new AtomicBoolean(true);
        private final Consumer<String> log; private final Thread thread;
        private Instancia(int porta,Consumer<String> log)throws IOException{
            DatabaseManager.inicializar();
            this.log=log;LOGGER=log==null?System.out::println:s->{System.out.println(s);log.accept(s);};server=new ServerSocket(porta);
            thread=new Thread(()->{while(rodando.get()){try{Socket s=server.accept();emitir("Cliente conectado: "+s.getInetAddress());new Thread(new ClienteHandler(s),"cliente-"+s.getPort()).start();}catch(IOException e){if(rodando.get())emitir("Falha no listener: "+e.getMessage());}}},"servidor-tcp");thread.setDaemon(true);thread.start();emitir("Servidor iniciado na porta "+porta);
        }
        private void emitir(String s){registrarLog(s);}
        public int porta(){return server.getLocalPort();}
        @Override public void close(){rodando.set(false);try{server.close();}catch(IOException ignored){}emitir("Servidor parado.");}
    }
    public static Instancia iniciar(int porta,Consumer<String> log)throws IOException{return new Instancia(porta,log);}
    public static void main(String[] args){Scanner sc=new Scanner(System.in);System.out.print("Digite a porta para abrir o servidor: ");int p=sc.nextInt();try(Instancia ignored=iniciar(p,System.out::println)){System.out.println("Servidor ativo. Encerre com Ctrl+C.");new java.util.concurrent.CountDownLatch(1).await();}catch(Exception e){System.err.println("Erro ao iniciar servidor: "+e.getMessage());}}
}
