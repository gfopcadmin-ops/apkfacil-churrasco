package com.apkfacil.churrasco;

import android.app.Activity;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.apkfacil.uikit.Ui;

/**
 * Churrasco Perfeito — calculadora de churrasco: quantidade de carne, bebidas e acompanhamentos
 * por pessoa, com lista de compras e custo estimado. APK Fácil, com.apkfacil.churrasco.
 */
public class MainActivity extends Activity {
    private static final int C1 = 0xFFB91C1C, C2 = 0xFFF97316;
    private static final int DARK = 0xFF2B1210, AMBER = 0xFFFFD166, LIGHT = 0xFFFFE7D4;
    private static final int GREEN = 0xFFBBF7D0;

    private Ui ui;
    private EditText hh, mm, cc, precoCarne;
    private LinearLayout out;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        ui = new Ui(this);
        ui.statusBar(C1);
        LinearLayout root = ui.col();
        root.addView(ui.hero("APK Fácil · Churrasco de domingo", "Churrasco Perfeito",
                "Quantidade certa por pessoa, lista de compras e custo estimado — sem faltar e sem sobrar.", C1, C2));
        LinearLayout body = ui.body();
        root.addView(body);

        LinearLayout form = ui.card();
        form.addView(ui.tv("Quem vem ao churrasco?", 17, ui.ink, true));
        LinearLayout r = ui.row();
        String[] hints = {"Homens", "Mulheres", "Crianças"};
        EditText[] inputs = new EditText[3];
        for (int i = 0; i < 3; i++) {
            LinearLayout c = ui.col();
            c.addView(ui.tv(hints[i], 12.5f, ui.muted, false));
            EditText e = (EditText) ui.input("0", true);
            e.setText(i < 2 ? "4" : "2");
            inputs[i] = e;
            c.addView(e, ui.match(6));
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
            if (i < 2) lp.rightMargin = ui.dp(8);
            r.addView(c, lp);
        }
        hh = inputs[0]; mm = inputs[1]; cc = inputs[2];
        form.addView(r, ui.match(6));

        form.addView(ui.tv("Preço médio da carne bovina (R$/kg)", 13, ui.muted, false), ui.match(12));
        precoCarne = (EditText) ui.input("Ex.: 79,90", false);
        precoCarne.setText("79,90");
        form.addView(precoCarne, ui.match(6));
        body.addView(form);

        TextView calc = ui.button("Montar meu churrasco", C1, C2);
        calc.setOnClickListener(new View.OnClickListener() { public void onClick(View v) { calc(); } });
        body.addView(calc);

        out = ui.col();
        body.addView(out);

        LinearLayout tips = ui.card();
        tips.addView(ui.tv("Dicas para não errar o ponto", 16, ui.ink, true));
        tips.addView(tip("1. Acerte o fogo", "Carvão aceso 30–40 min antes de colocar a carne. O ponto ideal é brasa cinzenta, sem labareda."));
        tips.addView(tip("2. Temperatura segura", "Carne bovina pode ser servida ao ponto, mas frango e linguiça precisam estar bem cozidos (73 °C no centro)."));
        tips.addView(tip("3. Ordem na grelha", "Comece pela carne com mais gordura (picanha, contrafilé) e deixe a linguiça e o pão de alho para depois."));
        tips.addView(tip("4. Bebida gelada", "Calcule 1 kg de gelo para cada 4 pessoas e guarde as bebidas na caixa térmica com gelo e água."));
        tips.addView(tip("5. Ansiedade zero", "Cerca de 450 g de carne por adulto (com linguiça e frango inclusos) é a conta clássica do churrasco brasileiro."));
        body.addView(tips);

        TextView foot = ui.tv("Feito pela APK Fácil · preços de referência médios (capital, 2026). Ajuste o valor da carne conforme sua região e os acompanhamentos já disponíveis em casa.", 12, ui.muted, false);
        foot.setPadding(0, ui.dp(14), 0, 0);
        body.addView(foot);

        setContentView(ui.scroll(root));
        calc();
    }

    private LinearLayout tip(String t, String d) {
        LinearLayout c = ui.col();
        c.setPadding(0, ui.dp(8), 0, 0);
        c.addView(ui.tv(t, 14.5f, ui.ink, true));
        c.addView(ui.tv(d, 13, ui.muted, false));
        return c;
    }

    private LinearLayout item(String name, String qty, String cost) {
        LinearLayout r = ui.row();
        r.setPadding(0, ui.dp(6), 0, ui.dp(6));
        LinearLayout c = ui.col();
        c.addView(ui.tv(name, 14, ui.ink, true));
        c.addView(ui.tv(qty, 12.5f, ui.muted, false));
        r.addView(c, ui.weight(1f));
        r.addView(ui.tv(cost, 14, ui.ink, true));
        return r;
    }

    private void calc() {
        out.removeAllViews();
        int h = (int) Math.max(0, Math.round(orZero(hh)));
        int m = (int) Math.max(0, Math.round(orZero(mm)));
        int c = (int) Math.max(0, Math.round(orZero(cc)));
        int pessoas = h + m + c;
        if (pessoas <= 0) { ui.toast("Informe pelo menos 1 pessoa"); return; }
        if (pessoas > 2000) { ui.toast("Muitas pessoas! Confira os números."); return; }
        double pCarne = Ui.parse(precoCarne.getText().toString());
        if (!(pCarne > 0)) pCarne = 79.90;

        double adultos = h + m;
        double kgCarne = h * 0.45 + m * 0.35 + c * 0.20;
        double kgBovina = kgCarne * 0.65, kgLinguica = kgCarne * 0.20, kgFrango = kgCarne * 0.15;
        double latasCerveja = h * 2.0 + m * 1.4; // 350 ml
        double litrosRefri = m * 0.35 + c * 0.60 + h * 0.10;
        double litrosAgua = pessoas * 0.30;
        double kgGelo = pessoas * 0.30;
        double paoAlho = adultos * 1.2;
        double kgFarofa = pessoas * 0.08;
        double kgCarvao = Math.max(1, Math.ceil(pessoas / 3.0));

        // reference prices (BRL)
        double pBovina = pCarne, pLing = 32.90, pFrango = 16.90, pLata = 5.20, pRefri = 6.50, pAgua = 2.80,
                pGelo = 4.00, pPao = 1.80, pFarofa = 12.90, pCarvao = 9.90;
        double cBovina = kgBovina * pBovina, cLing = kgLinguica * pLing, cFrango = kgFrango * pFrango;
        double cCerv = latasCerveja * pLata, cRefri = litrosRefri * pRefri, cAgua = litrosAgua * pAgua,
                cGelo = kgGelo * pGelo, cPao = paoAlho * pPao, cFarofa = kgFarofa * pFarofa, cCarvao = kgCarvao * pCarvao;
        double total = cBovina + cLing + cFrango + cCerv + cRefri + cAgua + cGelo + cPao + cFarofa + cCarvao;

        LinearLayout p = ui.panel(DARK, 26, 18);
        p.setLayoutParams(ui.match(16));
        p.addView(ui.tv("CUSTO ESTIMADO · " + pessoas + " PESSOAS", 11.5f, 0xFFFFC9A8, true));
        TextView big = ui.tv(Ui.brl(total), 31, AMBER, true);
        big.setPadding(0, ui.dp(4), 0, ui.dp(2));
        p.addView(big);
        p.addView(ui.tv("≈ " + Ui.brl(total / pessoas) + " por pessoa · " + Ui.num(kgCarne, 2) + " kg de carne no total", 12.5f, 0xFFFFC9A8, false));
        p.addView(ui.divider());
        kv(p, "Carne bovina", Ui.num(kgBovina, 2) + " kg", GREEN);
        kv(p, "Linguiça", Ui.num(kgLinguica, 2) + " kg", GREEN);
        kv(p, "Frango", Ui.num(kgFrango, 2) + " kg", GREEN);
        kv(p, "Cerveja", (int) Math.ceil(latasCerveja) + " latas 350 ml", GREEN);
        kv(p, "Refrigerante", Ui.num(litrosRefri, 2) + " L", GREEN);
        kv(p, "Água", Ui.num(litrosAgua, 2) + " L", GREEN);
        kv(p, "Gelo", Ui.num(kgGelo, 2) + " kg", GREEN);
        p.addView(ui.tv("Estimativa com preços médios de referência. Bebidas alcoólicas: consumo moderado e responsável — nunca dirija após beber.", 12, 0xFFFFC9A8, false));
        out.addView(p);

        LinearLayout lc = ui.card();
        lc.addView(ui.tv("Lista de compras", 15.5f, ui.ink, true));
        lc.addView(item("Carne bovina (picanha, contrafilé ou alcatra)", Ui.num(kgBovina, 2) + " kg", Ui.brl(cBovina)));
        lc.addView(divider());
        lc.addView(item("Linguiça (toscana ou suína)", Ui.num(kgLinguica, 2) + " kg", Ui.brl(cLing)));
        lc.addView(divider());
        lc.addView(item("Frango (asa, coxinha ou peito)", Ui.num(kgFrango, 2) + " kg", Ui.brl(cFrango)));
        lc.addView(divider());
        lc.addView(item("Cerveja (lata 350 ml)", (int) Math.ceil(latasCerveja) + " latas", Ui.brl(cCerv)));
        lc.addView(divider());
        lc.addView(item("Refrigerante", Ui.num(litrosRefri, 2) + " L", Ui.brl(cRefri)));
        lc.addView(divider());
        lc.addView(item("Água mineral", Ui.num(litrosAgua, 2) + " L", Ui.brl(cAgua)));
        lc.addView(divider());
        lc.addView(item("Gelo", Ui.num(kgGelo, 2) + " kg", Ui.brl(cGelo)));
        lc.addView(divider());
        lc.addView(item("Pão de alho", (int) Math.ceil(paoAlho) + " unidades", Ui.brl(cPao)));
        lc.addView(divider());
        lc.addView(item("Farofa pronta", Ui.num(kgFarofa, 2) + " kg", Ui.brl(cFarofa)));
        lc.addView(divider());
        lc.addView(item("Carvão", Ui.num(kgCarvao, 0) + " kg", Ui.brl(cCarvao)));
        out.addView(lc);
        out.requestFocus();
    }

    private double orZero(EditText e) {
        double v = Ui.parse(e.getText().toString());
        return v == v ? v : 0;
    }

    private View divider() {
        View v = new View(this);
        v.setBackgroundColor(ui.line);
        v.setLayoutParams(new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, ui.dp(1)));
        return v;
    }

    private void kv(LinearLayout box, String k, String v, int col) {
        LinearLayout r = ui.row();
        r.setPadding(0, ui.dp(5), 0, ui.dp(5));
        r.addView(ui.tv(k, 13.5f, 0xFFFFC9A8, false), ui.weight(1f));
        TextView c = ui.tv(v, 14.5f, col, true);
        c.setGravity(Gravity.END);
        r.addView(c);
        box.addView(r);
    }
}
