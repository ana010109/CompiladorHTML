package validadorhtml;

import java.io.*;
import java.util.regex.*;

public class ValidadorHTML {
    private static final Pattern TAG_PATTERN = 
        Pattern.compile("<\\s*(/?)\\s*([a-zA-Z][a-zA-Z0-9]*)\\b[^>]*>");
    
    private static final Pattern COMMENT_PATTERN = 
        Pattern.compile("<!--[\\s\\S]*?-->");
    
    private static final String[] SINGLETON_TAGS = {
        "meta", "base", "br", "col", "command", "embed",
        "hr", "img", "input", "link", "param", "source", "!doctype"
    };

    public ErroLeitura validarHTML(File htmlArq) throws IOException {
        PilhaLista<String> pilhaTags = new PilhaLista<>();
        ListaEncadeada<ContadorDeTags> contagemTags = new ListaEncadeada<>();
        
        StringBuilder documento = new StringBuilder();
        int numLinha = 0;

        try (BufferedReader reader = new BufferedReader(new FileReader(htmlArq))) {
            String linha;
            while ((linha = reader.readLine()) != null) {
                documento.append(linha).append("\n");
                numLinha++;
            }
        }
        
        String conteudoHTML = documento.toString();
        conteudoHTML = COMMENT_PATTERN.matcher(conteudoHTML).replaceAll("");
        
        Matcher matcher = TAG_PATTERN.matcher(conteudoHTML);
        
        while (matcher.find()) {
            
            int linhaAtual = contarLinhasAte(conteudoHTML, matcher.start());
            String tagNome = matcher.group(2).toLowerCase();
            boolean ehNormal = !matcher.group(1).isEmpty();
            boolean ehAutoFechamento = matcher.group(0).endsWith("/>");
            
            atualizarContador(contagemTags, tagNome);
            
            if (ehSingleton(tagNome) || ehAutoFechamento) {
                continue;
            }
            
            if (ehNormal) {
                try {
                    String tagEsperada = pilhaTags.pop();
                    if (!tagEsperada.equals(tagNome)) {
                        return new ErroLeitura(linhaAtual, tagNome,
                            "Tag de fechamento incorreta. Esperado: </" + tagEsperada + ">");
                    }
                } catch (PilhaVaziaException e) {
                    return new ErroLeitura(linhaAtual, tagNome,
                        "A pilha de tags está vazia");
                }
            } else {
                pilhaTags.push(tagNome);
            }
        }

        if (!pilhaTags.estaVazia()) {
            String tagNaoFechada = pilhaTags.peek();
            return new ErroLeitura(numLinha, tagNaoFechada,
                "Tag não fechada: <" + tagNaoFechada + ">");
        }
        
        return null;
    }
    
    private int contarLinhasAte(String texto, int posicao) {
        int contadorLinhas = 1;
        for (int i = 0; i < posicao && i < texto.length(); i++) {
            if (texto.charAt(i) == '\n') {
                contadorLinhas++;
            }
        }
        return contadorLinhas;
    }
    
    private boolean ehSingleton(String tag) {
        for (String singleton : SINGLETON_TAGS) {
            if (singleton.equalsIgnoreCase(tag)) {
                return true;
            }
        }
        return false;
    }
    
public ListaEncadeada<ContadorDeTags> contarTags(File htmlArq) throws IOException {
    ListaEncadeada<ContadorDeTags> contadorTags = new ListaEncadeada<>();
    StringBuilder conteudo = new StringBuilder();


    try (BufferedReader reader = new BufferedReader(new FileReader(htmlArq))) {
        String linha;
        while ((linha = reader.readLine()) != null) {
            conteudo.append(linha).append("\n");
        }
    }


    String html = COMMENT_PATTERN.matcher(conteudo.toString()).replaceAll("");
    Matcher matcher = TAG_PATTERN.matcher(html);
    // Processar cada tag encontrada
    while (matcher.find()) {
        String tagNome = matcher.group(2).toLowerCase();
        boolean ehFechamento = matcher.group(1).equals("/");
  

        // Contar apenas tags de abertura
        if (!ehFechamento) {
            atualizarContador(contadorTags, tagNome);
        }
    }

    return contadorTags;
}
    private void atualizarContador(ListaEncadeada<ContadorDeTags> lista, String tag) {
        NoLista<ContadorDeTags> no = lista.getPrimeiro();
        while (no != null) {
            if (no.getInfo().getTag().equals(tag)) {
                no.getInfo().incrementar();
                return;
            }
            no = no.getProximo();
        }
        lista.inserir(new ContadorDeTags(tag, 1));
    }
}