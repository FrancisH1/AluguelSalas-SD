package org.example.servidor;

import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

/** Registro em memoria das conexoes TCP e dos usuarios autenticados. */
public final class ConexoesAtivas {
    private static final Map<String,AtomicInteger> CONTAGEM=new ConcurrentHashMap<>();
    private static final Map<String,String> USUARIOS=new ConcurrentHashMap<>();
    private ConexoesAtivas(){}
    public static void vincular(String token){vincular(token,null);}
    public static void vincular(String token,String usuario){if(token!=null){CONTAGEM.computeIfAbsent(token,k->new AtomicInteger()).incrementAndGet();if(usuario!=null)USUARIOS.put(token,usuario);}}
    public static void identificar(String token,String usuario){if(token!=null&&usuario!=null)USUARIOS.put(token,usuario);}
    public static void desvincular(String token){if(token!=null){CONTAGEM.computeIfPresent(token,(k,n)->n.decrementAndGet()<=0?null:n);if(!CONTAGEM.containsKey(token))USUARIOS.remove(token);}}
    public static boolean temConexaoViva(String token){return token!=null&&CONTAGEM.containsKey(token);}
    public static int quantidade(){return CONTAGEM.values().stream().mapToInt(AtomicInteger::get).sum();}
    public static Set<String> usuarios(){return USUARIOS.values().stream().collect(Collectors.toUnmodifiableSet());}
}
