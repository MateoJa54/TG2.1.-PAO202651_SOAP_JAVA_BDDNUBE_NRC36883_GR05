package ec.edu.monster;

import android.Manifest;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.os.Bundle;
import android.os.Looper;
import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import com.google.mlkit.vision.barcode.common.Barcode;
import com.google.mlkit.vision.codescanner.GmsBarcodeScanner;
import com.google.mlkit.vision.codescanner.GmsBarcodeScannerOptions;
import com.google.mlkit.vision.codescanner.GmsBarcodeScanning;
import ec.edu.monster.controlador.ControladorBanco;
import ec.edu.monster.modelo.RespuestaSoap;
import ec.edu.monster.servicio.FrankfurterService;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import org.json.JSONArray;
import org.json.JSONObject;

/** QR, conversión y localización de agencias para la app móvil. */
public final class MashupActivity extends Activity {
    public static final String EXTRA_ENDPOINT = "endpoint";
    public static final String EXTRA_TOKEN = "token";
    public static final String EXTRA_FEATURE = "mashup_feature";
    public static final int FEATURE_QR = 0, FEATURE_CONVERSION = 1, FEATURE_AGENCIES = 2;
    private static final int PERMISO_UBICACION = 71;
    private static final int NAVY = Color.rgb(17, 48, 78), TEAL = Color.rgb(0, 125, 112);
    private static final int MUTED = Color.rgb(103, 117, 132), CANVAS = Color.rgb(246, 248, 251);
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final FrankfurterService frankfurter = new FrankfurterService();
    private ControladorBanco controller;
    private LinearLayout content;
    private EditText qrText, qrAmount;
    private TextView qrResult;
    private LinearLayout qrMerchantCard, qrResultCard;
    private Button qrPay;
    private String verifiedQr, merchantName, merchantCurrency, idempotencyKey;
    private Spinner qrAccountSpinner, conversionAccountSpinner;
    private final List<Map<?, ?>> activeAccounts = new ArrayList<>();
    private Spinner targetCurrency;
    private TextView conversionResult;
    private LinearLayout conversionResultCard;
    private WebView mapView;
    private TextView agencyStatus;
    private boolean directFeatureLaunch;
    private JSONArray agenciesJson = new JSONArray();
    private LocationListener locationListener;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        String endpoint = getIntent().getStringExtra(EXTRA_ENDPOINT);
        String token = getIntent().getStringExtra(EXTRA_TOKEN);
        if (endpoint == null || token == null) {
            Toast.makeText(this, "La sesión ya no está disponible. Inicia sesión de nuevo.", Toast.LENGTH_LONG).show();
            finish();
            return;
        }
        controller = new ControladorBanco(endpoint, token);
        int feature = getIntent().getIntExtra(EXTRA_FEATURE, -1);
        directFeatureLaunch = feature >= 0;
        if (feature == FEATURE_QR) showQr();
        else if (feature == FEATURE_CONVERSION) showConversion();
        else if (feature == FEATURE_AGENCIES) showAgencies();
        else showHome();
    }

    private void base(String title) {
        getWindow().setStatusBarColor(NAVY);
        getWindow().setNavigationBarColor(CANVAS);
        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.setBackgroundColor(CANVAS);
        content = column();
        content.setPadding(dp(20), dp(16), dp(20), dp(28));
        scroll.addView(content);
        setContentView(scroll);
        Button back = new Button(this);
        back.setAllCaps(false);
        back.setText("‹  " + title);
        back.setTextColor(NAVY);
        back.setGravity(Gravity.START | Gravity.CENTER_VERTICAL);
        back.setBackgroundColor(Color.TRANSPARENT);
        back.setOnClickListener(v -> { if (directFeatureLaunch) finish(); else showHome(); });
        content.addView(back, new LinearLayout.LayoutParams(-1, dp(52)));
    }

    private void showHome() {
        verifiedQr = null;
        base("Servicios Mashup");
        content.addView(text("Servicios Mashup", 25, NAVY, true));
        TextView hint = text("Funciones conectadas al SOAP de EurekaBank y a servicios externos.", 14, MUTED, false);
        hint.setPadding(0, dp(7), 0, dp(20));
        content.addView(hint);
        content.addView(cardButton(R.drawable.ic_qr_code, "Pagar con QR", "Escanea o ingresa el código del comercio", this::showQr));
        content.addView(cardButton(R.drawable.ic_currency, "Convertir saldo", "Consulta la tasa y visualiza el equivalente", this::showConversion));
        content.addView(cardButton(R.drawable.ic_location, "Agencias cercanas", "Ubicación, mapa y alternativas de ruta", this::showAgencies));
    }

    private View cardButton(int iconId, String title, String subtitle, Runnable action) {
        LinearLayout card = column();
        card.setPadding(dp(15), dp(15), dp(15), dp(15));
        card.setBackground(roundRect(Color.WHITE, dp(18), Color.rgb(222, 229, 236)));
        LinearLayout heading = row();
        heading.setGravity(Gravity.CENTER_VERTICAL);
        ImageView icon = new ImageView(this);
        icon.setImageResource(iconId);
        icon.setImageTintList(android.content.res.ColorStateList.valueOf(TEAL));
        LinearLayout iconHolder = new LinearLayout(this); iconHolder.setGravity(Gravity.CENTER);
        iconHolder.setBackground(roundRect(Color.rgb(229, 243, 240), dp(12), Color.rgb(229, 243, 240)));
        iconHolder.addView(icon, new LinearLayout.LayoutParams(dp(42), dp(42)));
        heading.addView(iconHolder);
        LinearLayout copy = column(); copy.setPadding(dp(12), 0, 0, 0);
        copy.addView(text(title, 17, NAVY, true));
        copy.addView(text(subtitle, 13, MUTED, false));
        heading.addView(copy, new LinearLayout.LayoutParams(0, -2, 1));
        card.addView(heading);
        Button button = primary("Abrir servicio", action);
        LinearLayout.LayoutParams bp = new LinearLayout.LayoutParams(-1, dp(46)); bp.topMargin = dp(14);
        card.addView(button, bp);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-1, -2);
        params.bottomMargin = dp(13);
        card.setLayoutParams(params);
        return card;
    }

    private void showQr() {
        base("Pago QR");
        LinearLayout intro = card();
        intro.addView(sectionHeading(R.drawable.ic_qr_code, "Paga con código QR", "Compra rápida y segura"));
        TextView introNote = text("Escanea el QR del comercio o pega aquí su código. Revisa el comercio y el importe antes de autorizar.", 13, MUTED, false);
        introNote.setPadding(dp(35), dp(8), dp(2), 0);
        intro.addView(introNote);
        content.addView(intro);

        View scan = iconPrimary(R.drawable.ic_qr_code, "Escanear código QR", "Se abrirá la cámara segura", this::scanQr);
        LinearLayout.LayoutParams scanP = new LinearLayout.LayoutParams(-1, dp(68)); scanP.topMargin = dp(12);
        content.addView(scan, scanP);

        LinearLayout codeCard = card();
        codeCard.addView(sectionHeading(R.drawable.ic_qr_code, "Código del comercio", "También puedes ingresarlo manualmente"));
        qrText = input("EUREKABANK|PAY|…", InputType.TYPE_CLASS_TEXT);
        qrText.setTextSize(13);
        qrText.setHorizontallyScrolling(true);
        qrText.setSingleLine(true);
        qrText.setCompoundDrawablesWithIntrinsicBounds(R.drawable.ic_qr_code, 0, 0, 0);
        qrText.setCompoundDrawableTintList(android.content.res.ColorStateList.valueOf(MUTED));
        qrText.setCompoundDrawablePadding(dp(10));
        LinearLayout.LayoutParams codeInputP = new LinearLayout.LayoutParams(-1, dp(52)); codeInputP.topMargin = dp(11);
        codeCard.addView(qrText, codeInputP);
        Button verify = primary("Verificar comercio", this::verifyQr);
        LinearLayout.LayoutParams verifyP = new LinearLayout.LayoutParams(-1, dp(48)); verifyP.topMargin = dp(10);
        codeCard.addView(verify, verifyP);
        content.addView(codeCard);

        qrMerchantCard = card();
        qrMerchantCard.setVisibility(View.GONE);
        content.addView(qrMerchantCard);

        LinearLayout paymentCard = card();
        paymentCard.addView(sectionHeading(R.drawable.ic_wallet, "Datos del pago", "Selecciona la cuenta y el importe"));
        TextView accountLabel = text("CUENTA DE ORIGEN", 11, MUTED, true);
        accountLabel.setPadding(dp(4), dp(15), 0, dp(5));
        paymentCard.addView(accountLabel);
        qrAccountSpinner = new Spinner(this);
        styleSpinner(qrAccountSpinner);
        qrAccountSpinner.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item,
                new String[]{"Verifica el comercio para cargar tus cuentas"}));
        paymentCard.addView(qrAccountSpinner);
        TextView amountLabel = text("IMPORTE · MÁXIMO 2 DECIMALES", 11, MUTED, true);
        amountLabel.setPadding(dp(4), dp(15), 0, dp(5));
        paymentCard.addView(amountLabel);
        qrAmount = input("0,00", InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
        qrAmount.setCompoundDrawablesWithIntrinsicBounds(R.drawable.ic_currency, 0, 0, 0);
        qrAmount.setCompoundDrawableTintList(android.content.res.ColorStateList.valueOf(TEAL));
        qrAmount.setCompoundDrawablePadding(dp(10));
        paymentCard.addView(qrAmount, new LinearLayout.LayoutParams(-1, dp(52)));
        content.addView(paymentCard);

        qrPay = primary("Confirmar y pagar", this::confirmPayment); qrPay.setEnabled(false);
        qrPay.setCompoundDrawablesWithIntrinsicBounds(R.drawable.ic_lock, 0, 0, 0);
        qrPay.setCompoundDrawableTintList(android.content.res.ColorStateList.valueOf(Color.WHITE));
        qrPay.setCompoundDrawablePadding(dp(10));
        LinearLayout.LayoutParams payP = new LinearLayout.LayoutParams(-1, dp(54)); payP.topMargin = dp(13);
        content.addView(qrPay, payP);
        qrResultCard = card();
        qrResultCard.setVisibility(View.GONE);
        qrResult = text("", 13, MUTED, false);
        qrResultCard.addView(qrResult);
        content.addView(qrResultCard);
        qrText.addTextChangedListener(invalidatePayment(true));
        qrAccountSpinner.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() {
            @Override public void onItemSelected(android.widget.AdapterView<?> parent, View view, int position, long id) { idempotencyKey = null; }
            @Override public void onNothingSelected(android.widget.AdapterView<?> parent) { idempotencyKey = null; }
        });
        qrAmount.addTextChangedListener(invalidatePayment(false));
    }

    private void scanQr() {
        try {
            GmsBarcodeScannerOptions options = new GmsBarcodeScannerOptions.Builder()
                    .setBarcodeFormats(Barcode.FORMAT_QR_CODE).enableAutoZoom().build();
            GmsBarcodeScanner scanner = GmsBarcodeScanning.getClient(this, options);
            scanner.startScan().addOnSuccessListener(barcode -> {
                String value = barcode.getRawValue();
                if (value != null) { qrText.setText(value); verifyQr(); }
            }).addOnFailureListener(error -> Toast.makeText(this,
                    "No se pudo abrir el lector QR. Actualiza Google Play Services o ingresa el código manualmente.",
                    Toast.LENGTH_LONG).show());
        } catch (RuntimeException error) {
            Toast.makeText(this, "El lector QR no está disponible en este dispositivo. Puedes ingresar el código manualmente.",
                    Toast.LENGTH_LONG).show();
        }
    }

    private void verifyQr() {
        String raw = qrText.getText().toString().trim();
        if (!raw.startsWith("EUREKABANK|PAY|")) { qrText.setError("No corresponde a un QR de EurekaBank."); return; }
        runAsync("Verificando comercio…", () -> controller.consultarComercioQr(raw), response -> {
            if (ok(response)) {
                Object comercio = response.getDatos().get("comercio");
                if (!(comercio instanceof Map)) { qrResult.setText("La respuesta no incluyó datos del comercio."); return; }
                Map<?, ?> fields = (Map<?, ?>) comercio;
                verifiedQr = raw;
                merchantName = string(fields.get("nombre"), "Comercio EurekaBank");
                merchantCurrency = currencyCode(string(fields.get("moneda"), "02"));
                qrMerchantCard.removeAllViews();
                qrMerchantCard.addView(sectionHeading(R.drawable.ic_check, "Comercio verificado", "Confirma los datos antes de pagar"));
                qrMerchantCard.addView(detailRow(R.drawable.ic_bank, "Comercio", merchantName));
                qrMerchantCard.addView(detailRow(R.drawable.ic_currency, "Moneda", merchantCurrency));
                qrMerchantCard.addView(detailRow(R.drawable.ic_check, "Estado", string(fields.get("estado"), "ACTIVO")));
                qrMerchantCard.setVisibility(View.VISIBLE); qrPay.setEnabled(true);
                qrResult.setText(response.getCodigo() + " · " + response.getMensaje());
                qrResultCard.setVisibility(View.VISIBLE);
                loadAccounts(qrAccountSpinner);
            } else { qrMerchantCard.setVisibility(View.GONE); qrPay.setEnabled(false); showServerResponse(qrResult, response); }
        });
    }

    private void confirmPayment() {
        if (verifiedQr == null) { qrResult.setText("Verifica primero el comercio."); return; }
        Map<?, ?> selected = selectedAccount(qrAccountSpinner);
        String account = selected == null ? "" : String.valueOf(selected.get("codigo"));
        String amount = qrAmount.getText().toString().trim().replace(',', '.');
        if (account.isEmpty()) { qrResult.setText("No hay cuentas activas disponibles para el pago."); return; }
        try {
            BigDecimal value = new BigDecimal(amount);
            if (value.signum() <= 0 || value.scale() > 2) throw new NumberFormatException();
        } catch (NumberFormatException ex) { qrAmount.setError("Usa un importe mayor que cero con máximo dos decimales"); return; }
        View focus = getCurrentFocus();
        if (focus != null) {
            ((InputMethodManager) getSystemService(INPUT_METHOD_SERVICE)).hideSoftInputFromWindow(focus.getWindowToken(), 0);
            focus.clearFocus();
        }
        LinearLayout confirmCard = column();
        confirmCard.setPadding(dp(22), dp(18), dp(22), dp(8));
        confirmCard.addView(sectionHeading(R.drawable.ic_lock, "Confirmar pago", "Verifica el resumen antes de autorizar"));
        confirmCard.addView(detailRow(R.drawable.ic_bank, "Comercio", merchantName));
        confirmCard.addView(detailRow(R.drawable.ic_wallet, "Cuenta de origen", account));
        TextView amountLabel = text(amount + " " + merchantCurrency, 24, TEAL, true);
        amountLabel.setGravity(Gravity.CENTER);
        amountLabel.setPadding(0, dp(15), 0, dp(15));
        confirmCard.addView(amountLabel);
        TextView consent = text("El pago se aplicará de inmediato a tu cuenta.", 12, MUTED, false);
        consent.setGravity(Gravity.CENTER);
        confirmCard.addView(consent);
        new AlertDialog.Builder(this).setView(confirmCard)
                .setNegativeButton("Volver", null)
                .setPositiveButton("Autorizar pago", (dialog, which) -> pay(account, amount))
                .show();
    }

    private void pay(String account, String amount) {
        if (idempotencyKey == null) idempotencyKey = UUID.randomUUID().toString();
        qrPay.setEnabled(false); qrPay.setText("Procesando pago…");
        executor.execute(() -> {
            try {
                RespuestaSoap response = controller.pagarConQr(verifiedQr, account, amount, idempotencyKey);
                runOnUiThread(() -> {
                    if (ok(response)) {
                        showPaymentReceipt(response, account, amount);
                        verifiedQr = null; idempotencyKey = null; qrPay.setEnabled(false);
                    } else { qrPay.setEnabled(true); qrPay.setText("Confirmar y pagar"); showServerResponse(qrResult, response); }
                });
            } catch (Exception ex) { runOnUiThread(() -> { qrPay.setEnabled(true); qrPay.setText("Confirmar y pagar"); qrResult.setText(friendly(ex)); qrResultCard.setVisibility(View.VISIBLE); }); }
        });
    }

    private void showPaymentReceipt(RespuestaSoap response, String sourceAccount, String requestedAmount) {
        Object rawPayment = response.getDatos().get("pago");
        Map<?, ?> payment = rawPayment instanceof Map ? (Map<?, ?>) rawPayment : new LinkedHashMap<>();
        String currency = currencyCode(string(payment.get("moneda"), "01"));
        String paidAmount = string(payment.get("monto"), requestedAmount);
        base("Comprobante de pago");
        LinearLayout successCard = column();
        successCard.setGravity(Gravity.CENTER);
        successCard.setPadding(dp(20), dp(22), dp(20), dp(22));
        successCard.setBackground(roundRect(Color.WHITE, dp(20), Color.rgb(222, 229, 236)));
        LinearLayout successIcon = new LinearLayout(this);
        successIcon.setGravity(Gravity.CENTER);
        successIcon.setBackground(roundRect(Color.rgb(226, 243, 239), dp(30), Color.rgb(226, 243, 239)));
        ImageView check = new ImageView(this); check.setImageResource(R.drawable.ic_check);
        check.setImageTintList(android.content.res.ColorStateList.valueOf(TEAL));
        successIcon.addView(check, new LinearLayout.LayoutParams(dp(36), dp(36)));
        successCard.addView(successIcon, new LinearLayout.LayoutParams(dp(62), dp(62)));
        TextView successTitle = text("Pago realizado", 22, NAVY, true);
        successTitle.setGravity(Gravity.CENTER); successTitle.setPadding(0, dp(13), 0, dp(3));
        successCard.addView(successTitle);
        TextView successSub = text("Tu comprobante está listo", 13, MUTED, false); successSub.setGravity(Gravity.CENTER);
        successCard.addView(successSub);
        TextView amountLabel = text(paidAmount + " " + currency, 27, TEAL, true);
        amountLabel.setGravity(Gravity.CENTER); amountLabel.setPadding(0, dp(15), 0, 0);
        successCard.addView(amountLabel);
        content.addView(successCard);

        LinearLayout receipt = card();
        receipt.addView(sectionHeading(R.drawable.ic_receipt, "Detalle de la operación", "Guarda la referencia del pago"));
        receipt.addView(detailRow(R.drawable.ic_bank, "Comercio", string(payment.get("nombreComercio"), merchantName)));
        receipt.addView(detailRow(R.drawable.ic_wallet, "Cuenta de origen", string(payment.get("cuentaOrigen"), sourceAccount)));
        receipt.addView(detailRow(R.drawable.ic_wallet, "Cuenta destino", string(payment.get("cuentaDestino"), "No informada")));
        receipt.addView(detailRow(R.drawable.ic_currency, "Importe", paidAmount + " " + currency));
        receipt.addView(detailRow(R.drawable.ic_check, "Estado", string(payment.get("estado"), "COMPLETADO")));
        receipt.addView(detailRow(R.drawable.ic_receipt, "Fecha", string(payment.get("fecha"), "No informada")));
        receipt.addView(detailRow(R.drawable.ic_qr_code, "Referencia", string(payment.get("referencia"), "No informada")));
        content.addView(receipt);

        LinearLayout balance = card();
        balance.setBackground(roundRect(Color.rgb(235, 247, 244), dp(16), Color.rgb(235, 247, 244)));
        balance.addView(detailRow(R.drawable.ic_wallet, "Saldo disponible", string(response.getDatos().get("saldoNuevo"), "No informado") + " " + currency));
        content.addView(balance);
        Button another = primary("Pagar otro QR", this::showQr);
        LinearLayout.LayoutParams anotherP = new LinearLayout.LayoutParams(-1, dp(50)); anotherP.topMargin = dp(14);
        content.addView(another, anotherP);
        Button back = secondary("Volver a servicios", () -> { if (directFeatureLaunch) finish(); else showHome(); });
        LinearLayout.LayoutParams backP = new LinearLayout.LayoutParams(-1, dp(50)); backP.topMargin = dp(9);
        content.addView(back, backP);
    }

    private void showConversion() {
        base("Conversión de saldo");
        content.addView(text("Conversión informativa", 23, NAVY, true));
        TextView note = text("Consulta el saldo por SOAP y aplica la tasa externa de Frankfurter. No modifica la cuenta.", 14, MUTED, false);
        note.setPadding(0, dp(6), 0, dp(15)); content.addView(note);
        label("Cuenta bancaria"); conversionAccountSpinner = new Spinner(this); content.addView(conversionAccountSpinner);
        styleSpinner(conversionAccountSpinner);
        loadAccounts(conversionAccountSpinner);
        label("Moneda destino");
        targetCurrency = new Spinner(this);
        String[] currencies = {"EUR", "USD", "PEN", "GBP", "CAD", "JPY", "CHF"};
        targetCurrency.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, currencies));
        styleSpinner(targetCurrency);
        content.addView(targetCurrency);
        content.addView(primary("Consultar y convertir", this::convert), spaced());
        conversionResultCard = column();
        conversionResultCard.setPadding(dp(16), dp(16), dp(16), dp(16));
        conversionResultCard.setBackground(roundRect(Color.WHITE, dp(18), Color.rgb(222, 229, 236)));
        LinearLayout.LayoutParams resultP = new LinearLayout.LayoutParams(-1, -2); resultP.topMargin = dp(14);
        conversionResult = text("El resultado de la conversión aparecerá aquí.", 14, MUTED, false);
        conversionResult.setPadding(dp(6), dp(5), dp(6), dp(5));
        conversionResultCard.addView(conversionResult);
        content.addView(conversionResultCard, resultP);
    }

    private void convert() {
        Map<?, ?> selected = selectedAccount(conversionAccountSpinner);
        String code = selected == null ? "" : String.valueOf(selected.get("codigo"));
        if (code.isEmpty()) { showConversionError("No hay cuentas activas disponibles."); return; }
        String target = String.valueOf(targetCurrency.getSelectedItem());
        conversionResultCard.removeAllViews();
        conversionResult = text("Consultando saldo y tasa…", 14, MUTED, false);
        conversionResultCard.addView(conversionResult);
        executor.execute(() -> {
            try {
                RespuestaSoap response = controller.ejecutar(1, code);
                if (!ok(response)) { runOnUiThread(() -> showConversionError(response.getCodigo() + " · " + response.getMensaje())); return; }
                Object accountValue = response.getDatos().get("cuenta");
                if (!(accountValue instanceof Map)) throw new IllegalStateException("La respuesta no contiene los datos de la cuenta.");
                Map<?, ?> account = (Map<?, ?>) accountValue;
                BigDecimal saldo = new BigDecimal(String.valueOf(account.get("saldo")));
                String currencyCode = string(account.get("moneda"), "02");
                String source = currencyCode(currencyCode);
                String description = string(account.get("descripcionMoneda"), source);
                FrankfurterService.Conversion result = frankfurter.convert(saldo, source, target);
                runOnUiThread(() -> renderConversionResult(string(account.get("codigo"), code),
                        result, description));
            } catch (Exception ex) { runOnUiThread(() -> showConversionError(friendly(ex))); }
        });
    }

    private void renderConversionResult(String account, FrankfurterService.Conversion result, String description) {
        conversionResultCard.removeAllViews();
        conversionResultCard.addView(sectionHeading(R.drawable.ic_currency, "Resultado de conversión", account));
        conversionResultCard.addView(detailRow(R.drawable.ic_wallet, "Saldo original",
                result.amount + " " + result.source + " · " + description));
        conversionResultCard.addView(detailRow(R.drawable.ic_currency, "Tasa aplicada",
                "1 " + result.source + " = " + result.rate + " " + result.target));
        conversionResultCard.addView(detailRow(R.drawable.ic_receipt, "Fecha de referencia", result.date));
        LinearLayout equivalent = detailRow(R.drawable.ic_check, "Equivalente estimado",
                result.converted + " " + result.target);
        equivalent.setBackground(roundRect(Color.rgb(235, 247, 244), dp(14), Color.rgb(235, 247, 244)));
        conversionResultCard.addView(equivalent);
        TextView disclaimer = text("Conversión referencial. No modifica el saldo bancario.", 12, MUTED, false);
        disclaimer.setPadding(dp(5), dp(13), dp(5), dp(2));
        conversionResultCard.addView(disclaimer);
    }

    private void showConversionError(String message) {
        conversionResultCard.removeAllViews();
        conversionResultCard.addView(detailRow(R.drawable.ic_info, "No se pudo convertir", message));
    }

    private void showAgencies() {
        base("Agencias y rutas");
        content.addView(text("Localizador de agencias", 23, NAVY, true));
        TextView instruction = text("Encuentra una agencia y compara rutas desde tu ubicación.", 14, MUTED, false);
        instruction.setPadding(0, dp(6), 0, dp(10)); content.addView(instruction);
        LinearLayout statusCard = card();
        statusCard.addView(sectionHeading(R.drawable.ic_location, "Agencias disponibles", "Estado del localizador"));
        agencyStatus = text("Cargando desde el servidor…", 13, MUTED, false);
        agencyStatus.setPadding(dp(35), dp(8), dp(4), dp(2));
        statusCard.addView(agencyStatus);
        content.addView(statusCard);
        Button retry = primary("Actualizar agencias", this::loadAgencies);
        LinearLayout.LayoutParams retryParams = new LinearLayout.LayoutParams(-1, dp(46));
        retryParams.topMargin = dp(9);
        content.addView(retry, retryParams);
        Button locationButton = primary("Usar mi ubicación", this::requestLocation);
        LinearLayout.LayoutParams locationParams = new LinearLayout.LayoutParams(-1, dp(50));
        locationParams.topMargin = dp(12);
        content.addView(locationButton, locationParams);
        mapView = new WebView(this);
        mapView.getSettings().setJavaScriptEnabled(true);
        mapView.getSettings().setDomStorageEnabled(true);
        mapView.setWebViewClient(new WebViewClient() {
            @Override public void onPageFinished(WebView view, String url) {
                view.evaluateJavascript("setAgencies(" + agenciesJson.toString() + ")", null);
            }
        });
        LinearLayout.LayoutParams mapParams = new LinearLayout.LayoutParams(-1, dp(490)); mapParams.topMargin = dp(12);
        content.addView(mapView, mapParams);
        mapView.loadDataWithBaseURL("https://unpkg.com/", mapHtml(), "text/html", "UTF-8", null);
        loadAgencies();
    }

    private void loadAgencies() {
        if (agencyStatus != null) agencyStatus.setText("Consultando agencias del servidor…");
        executor.execute(() -> {
            try {
                RespuestaSoap response = controller.listarAgencias();
                runOnUiThread(() -> {
                    if (!ok(response)) {
                        agencyStatus.setText(response.getCodigo() + " · " + response.getMensaje() + "\nRevisa que las agencias y ubicaciones estén cargadas en la base de datos.");
                        return;
                    }
                    Object raw = response.getDatos().get("agencias");
                    agenciesJson = serializeAgencies(raw);
                    mapView.evaluateJavascript("setAgencies(" + agenciesJson.toString() + ")", null);
                    agencyStatus.setText(agenciesJson.length() == 0
                            ? "No hay agencias activas con coordenadas. Revisa los datos de ubicación."
                            : agenciesJson.length() + " agencias activas · selecciona una para calcular la ruta.");
                });
            } catch (Exception ex) {
                runOnUiThread(() -> agencyStatus.setText("No se pudieron cargar las agencias. " + friendly(ex)));
            }
        });
    }

    private void requestLocation() {
        if (checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED
                && checkSelfPermission(Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION}, PERMISO_UBICACION);
            return;
        }
        locateOnce();
    }

    @Override public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode != PERMISO_UBICACION) return;
        boolean allowed = false;
        for (int result : grantResults) if (result == PackageManager.PERMISSION_GRANTED) allowed = true;
        if (allowed) locateOnce(); else Toast.makeText(this, "Ubicación denegada. Puedes tocar el mapa para marcar el origen.", Toast.LENGTH_LONG).show();
    }

    private void locateOnce() {
        try {
            LocationManager manager = (LocationManager) getSystemService(LOCATION_SERVICE);
            Location best = null;
            for (String provider : manager.getProviders(true)) {
                Location candidate = manager.getLastKnownLocation(provider);
                if (candidate != null && (best == null || candidate.getTime() > best.getTime())) best = candidate;
            }
            if (best != null) { setMapOrigin(best.getLatitude(), best.getLongitude(), "Tu ubicación actual"); return; }
            locationListener = new LocationListener() {
                @Override public void onLocationChanged(Location location) {
                    manager.removeUpdates(this);
                    setMapOrigin(location.getLatitude(), location.getLongitude(), "Tu ubicación actual");
                }
            };
            boolean requested = false;
            for (String provider : manager.getProviders(true)) {
                manager.requestSingleUpdate(provider, locationListener, Looper.getMainLooper()); requested = true;
            }
            if (!requested) Toast.makeText(this, "Activa la ubicación del dispositivo y vuelve a intentarlo.", Toast.LENGTH_LONG).show();
        } catch (SecurityException ex) {
            Toast.makeText(this, "No se concedió permiso de ubicación.", Toast.LENGTH_LONG).show();
        }
    }

    private void setMapOrigin(double latitude, double longitude, String label) {
        if (mapView != null) mapView.evaluateJavascript("setOrigin(" + latitude + "," + longitude + "," + JSONObject.quote(label) + ")", null);
    }

    private JSONArray serializeAgencies(Object raw) {
        List<?> items = raw instanceof List ? (List<?>) raw : raw instanceof Map ? Arrays.asList(raw) : new ArrayList<>();
        JSONArray result = new JSONArray();
        for (Object item : items) {
            if (!(item instanceof Map)) continue;
            Map<?, ?> source = (Map<?, ?>) item;
            try {
                double lat = Double.parseDouble(String.valueOf(source.get("latitud")));
                double lon = Double.parseDouble(String.valueOf(source.get("longitud")));
                if (Math.abs(lat) > 90 || Math.abs(lon) > 180) continue;
                JSONObject agency = new JSONObject();
                for (String key : new String[]{"codigo", "nombre", "ciudad", "direccion", "telefono", "horario", "servicios"})
                    agency.put(key, source.get(key) == null ? "" : String.valueOf(source.get(key)));
                agency.put("latitud", lat); agency.put("longitud", lon); result.put(agency);
            } catch (Exception ignored) { /* Omite agencias sin coordenadas válidas. */ }
        }
        return result;
    }

    private void loadAccounts(Spinner spinner) {
        spinner.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item,
                new String[]{"Cargando cuentas…"}));
        executor.execute(() -> {
            try {
                RespuestaSoap response = controller.listarCuentas();
                if (!ok(response)) {
                    runOnUiThread(() -> spinner.setAdapter(new ArrayAdapter<>(this,
                            android.R.layout.simple_spinner_dropdown_item, new String[]{response.getMensaje()})));
                    return;
                }
                Object raw = response.getDatos().get("cuentas");
                List<?> rows = raw instanceof List ? (List<?>) raw : raw instanceof Map ? Arrays.asList(raw) : new ArrayList<>();
                List<Map<?, ?>> active = new ArrayList<>();
                List<String> labels = new ArrayList<>();
                for (Object row : rows) {
                    if (!(row instanceof Map)) continue;
                    Map<?, ?> account = (Map<?, ?>) row;
                    if (!"ACTIVO".equalsIgnoreCase(String.valueOf(account.get("estado")))) continue;
                    active.add(account);
                    labels.add(string(account.get("codigo"), "Cuenta") + " · "
                            + string(account.get("nombreCliente"), "Cliente") + " · "
                            + string(account.get("saldo"), "0.00") + " "
                            + currencyCode(string(account.get("moneda"), "02")));
                }
                runOnUiThread(() -> {
                    activeAccounts.clear(); activeAccounts.addAll(active);
                    if (labels.isEmpty()) labels.add("No hay cuentas activas");
                    spinner.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, labels));
                });
            } catch (Exception ex) {
                runOnUiThread(() -> spinner.setAdapter(new ArrayAdapter<>(this,
                        android.R.layout.simple_spinner_dropdown_item, new String[]{friendly(ex)})));
            }
        });
    }

    private Map<?, ?> selectedAccount(Spinner spinner) {
        if (spinner == null || spinner.getSelectedItemPosition() < 0
                || spinner.getSelectedItemPosition() >= activeAccounts.size()) return null;
        return activeAccounts.get(spinner.getSelectedItemPosition());
    }

    private String currencyCode(String bankCurrency) { return "01".equals(bankCurrency) ? "PEN" : "USD"; }

    private TextWatcher invalidatePayment(boolean invalidateVerifiedQr) {
        return new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) { }
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) { }
            @Override public void afterTextChanged(Editable editable) {
                idempotencyKey = null;
                if (invalidateVerifiedQr && verifiedQr != null && !verifiedQr.equals(editable.toString().trim())) {
                    verifiedQr = null;
                    if (qrPay != null) qrPay.setEnabled(false);
                    if (qrMerchantCard != null) qrMerchantCard.setVisibility(View.GONE);
                }
            }
        };
    }

    private String mapHtml() {
        return "<!doctype html><html><head><meta name='viewport' content='width=device-width,initial-scale=1'>"
                + "<link rel='stylesheet' href='https://unpkg.com/leaflet@1.9.4/dist/leaflet.css'>"
                + "<style>*{box-sizing:border-box}html,body,#map{height:100%;margin:0;font:14px Arial,sans-serif}#tools{position:absolute;z-index:1000;top:12px;left:12px;right:12px;background:#fff;padding:12px;border-radius:16px;box-shadow:0 5px 18px #17334a33;border:1px solid #dee5ec}#agency{width:100%;height:42px;padding:0 10px;border:1px solid #d7e1e7;border-radius:10px;background:#f8fafb;color:#17334a;font-size:14px}#routeButton{width:100%;height:42px;margin-top:8px;border:0;border-radius:10px;background:#007d70;color:white;font-size:14px;font-weight:600}#status{padding:9px 2px 2px;color:#607386;font-size:12px;line-height:1.35}#routes{max-height:104px;overflow:auto}#routes button{width:100%;margin:4px 0;padding:9px;border:1px solid #dce5e9;border-radius:9px;background:#f3f8f7;color:#17334a;text-align:left;font-size:12px}.leaflet-popup-content-wrapper{border-radius:12px}</style></head><body>"
                + "<div id='map'></div><div id='tools'><select id='agency'><option value=''>Selecciona una agencia</option></select>"
                + "<button id='routeButton' onclick='route()'>Calcular alternativas de ruta</button><div id='status'>Usa tu ubicación o toca el mapa para marcar el origen.</div><div id='routes'></div></div>"
                + "<script src='https://unpkg.com/leaflet@1.9.4/dist/leaflet.js'></script><script>"
                + "const map=L.map('map').setView([-0.21,-78.5],11);L.tileLayer('https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png',{maxZoom:19,attribution:'© OpenStreetMap'}).addTo(map);"
                + "let agencies=[],origin=null,selected=null,routeLayers=[];const markers=L.layerGroup().addTo(map);"
                + "function setAgencies(data){agencies=data||[];markers.clearLayers();const sel=document.getElementById('agency');sel.innerHTML='<option value=\"\">Selecciona una agencia</option>';"
                + "agencies.forEach((a,i)=>{const m=L.marker([a.latitud,a.longitud]).addTo(markers).bindPopup(a.nombre+' · '+a.direccion);m.on('click',()=>{sel.value=i;choose(i)});const o=document.createElement('option');o.value=i;o.textContent=a.nombre+' — '+a.ciudad;sel.appendChild(o)});if(agencies.length)map.fitBounds(markers.getBounds(),{padding:[25,25]});}"
                + "function choose(i){selected=agencies[i];if(selected&&origin)route()}document.getElementById('agency').onchange=e=>{if(e.target.value!=='')choose(Number(e.target.value));};"
                + "function setOrigin(lat,lon,label){origin=[lat,lon];L.marker(origin).addTo(map).bindPopup(label).openPopup();document.getElementById('status').textContent=label;if(selected)route()}"
                + "map.on('click',e=>setOrigin(e.latlng.lat,e.latlng.lng,'Origen marcado en el mapa'));"
                + "async function route(){if(!origin){document.getElementById('status').textContent='Primero fija tu ubicación o toca el mapa.';return}if(!selected){document.getElementById('status').textContent='Selecciona una agencia.';return}"
                + "document.getElementById('status').textContent='Consultando OSRM…';const coords=origin[1]+','+origin[0]+';'+selected.longitud+','+selected.latitud;try{const r=await fetch('https://router.project-osrm.org/route/v1/driving/'+coords+'?alternatives=true&overview=full&geometries=geojson&steps=true');const d=await r.json();if(d.code!=='Ok'||!d.routes.length)throw Error('No hay rutas disponibles');draw(d.routes)}catch(e){document.getElementById('status').textContent='No se pudo consultar OSRM: '+e.message}}"
                + "function draw(routes){routeLayers.forEach(x=>map.removeLayer(x));routeLayers=[];const box=document.getElementById('routes');box.innerHTML='';let fastest=0,shortest=0;routes.forEach((r,i)=>{if(r.duration<routes[fastest].duration)fastest=i;if(r.distance<routes[shortest].distance)shortest=i});routes.forEach((r,i)=>{const line=L.geoJSON(r.geometry,{style:{color:i===fastest?'#007d70':'#81939b',weight:i===fastest?6:3,dashArray:i===fastest?'':'6 5'}}).addTo(map);routeLayers.push(line);const b=document.createElement('button');b.textContent='Ruta '+(i+1)+(i===fastest?' · rápida':'')+(i===shortest?' · corta':'')+' · '+(r.distance/1000).toFixed(1)+' km · '+Math.round(r.duration/60)+' min';b.onclick=()=>{routeLayers.forEach((l,j)=>l.setStyle({color:j===i?'#007d70':'#81939b',weight:j===i?6:3}));map.fitBounds(line.getBounds(),{padding:[24,24]})};box.appendChild(b)});document.getElementById('status').textContent=routes.length+' alternativa(s). Selecciona una ruta para destacarla.';map.fitBounds(routeLayers[fastest].getBounds(),{padding:[24,24]})}"
                + "window.setAgencies=setAgencies;window.setOrigin=setOrigin;</script></body></html>";
    }

    private void runAsync(String progress, SoapCall call, SoapResult result) {
        Toast.makeText(this, progress, Toast.LENGTH_SHORT).show();
        executor.execute(() -> {
            try { RespuestaSoap response = call.run(); runOnUiThread(() -> result.accept(response)); }
            catch (Exception ex) { runOnUiThread(() -> Toast.makeText(this, friendly(ex), Toast.LENGTH_LONG).show()); }
        });
    }

    private boolean ok(RespuestaSoap response) { return "OK".equalsIgnoreCase(response.getEstado()); }
    private void showServerResponse(TextView target, RespuestaSoap response) {
        target.setText(response.getCodigo() + " · " + response.getMensaje());
        if (target == qrResult && qrResultCard != null) qrResultCard.setVisibility(View.VISIBLE);
        if ("AUTH-003".equals(response.getCodigo()) || "AUTH-004".equals(response.getCodigo())) {
            Toast.makeText(this, "La sesión terminó. Regresa e inicia sesión nuevamente.", Toast.LENGTH_LONG).show();
        }
    }
    private String friendly(Exception ex) { return ex.getMessage() == null ? "No se pudo completar la operación." : ex.getMessage(); }
    private String string(Object value, String fallback) { return value == null || String.valueOf(value).isBlank() ? fallback : String.valueOf(value); }
    private String formatMap(Map<?, ?> values) {
        StringBuilder out = new StringBuilder();
        for (Map.Entry<?, ?> entry : values.entrySet()) {
            String key = String.valueOf(entry.getKey());
            if ("tokenQr".equalsIgnoreCase(key)) continue;
            out.append(key.replaceAll("([a-z])([A-Z])", "$1 $2")).append(": ").append(entry.getValue()).append('\n');
        }
        return out.toString().trim();
    }

    private LinearLayout card() {
        LinearLayout box = column(); box.setPadding(dp(15), dp(15), dp(15), dp(15));
        box.setBackground(roundRect(Color.WHITE, dp(16), Color.rgb(222, 229, 236)));
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2); p.topMargin = dp(12); box.setLayoutParams(p); return box;
    }
    private LinearLayout detailRow(int iconId, String title, String value) {
        LinearLayout item = row();
        item.setGravity(Gravity.CENTER_VERTICAL);
        item.setPadding(dp(9), dp(9), dp(9), dp(9));
        LinearLayout iconBox = new LinearLayout(this);
        iconBox.setGravity(Gravity.CENTER);
        iconBox.setBackground(roundRect(Color.rgb(229, 243, 240), dp(12), Color.rgb(229, 243, 240)));
        ImageView icon = new ImageView(this);
        icon.setImageResource(iconId);
        icon.setImageTintList(android.content.res.ColorStateList.valueOf(TEAL));
        iconBox.addView(icon, new LinearLayout.LayoutParams(dp(25), dp(25)));
        item.addView(iconBox, new LinearLayout.LayoutParams(dp(42), dp(42)));
        LinearLayout copy = column();
        copy.setPadding(dp(11), 0, 0, 0);
        copy.addView(text(title, 13, MUTED, true));
        TextView detail = text(value, 14, NAVY, false);
        detail.setPadding(0, dp(3), 0, 0);
        copy.addView(detail);
        item.addView(copy, new LinearLayout.LayoutParams(0, -2, 1));
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2);
        p.bottomMargin = dp(7);
        item.setLayoutParams(p);
        return item;
    }
    private View sectionHeading(int iconId, String title, String subtitle) {
        LinearLayout heading = row();
        heading.setGravity(Gravity.CENTER_VERTICAL);
        ImageView icon = new ImageView(this);
        icon.setImageResource(iconId);
        icon.setImageTintList(android.content.res.ColorStateList.valueOf(TEAL));
        heading.addView(icon, new LinearLayout.LayoutParams(dp(25), dp(25)));
        LinearLayout copy = column();
        copy.setPadding(dp(10), 0, 0, 0);
        copy.addView(text(title, 16, NAVY, true));
        copy.addView(text(subtitle, 12, MUTED, false));
        heading.addView(copy);
        return heading;
    }
    private void styleSpinner(Spinner spinner) {
        spinner.setPadding(dp(10), dp(4), dp(10), dp(4));
        spinner.setBackground(roundRect(Color.WHITE, dp(12), Color.rgb(222, 229, 236)));
        spinner.setMinimumHeight(dp(52));
    }
    private LinearLayout row() { LinearLayout view = new LinearLayout(this); view.setOrientation(LinearLayout.HORIZONTAL); return view; }
    private View cardWith(View child) { LinearLayout box = card(); box.addView(child); return box; }
    private void label(String value) {
        TextView label = text(value, 12, MUTED, true);
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2);
        p.topMargin = dp(14); p.bottomMargin = dp(5);
        content.addView(label, p);
    }
    private EditText edit(String hint, int inputType) {
        EditText field = input(hint, inputType);
        content.addView(field, new LinearLayout.LayoutParams(-1, dp(50))); return field;
    }
    private EditText input(String hint, int inputType) {
        EditText field = new EditText(this); field.setSingleLine(true); field.setHint(hint); field.setInputType(inputType);
        field.setTextSize(15); field.setPadding(dp(13), 0, dp(13), 0); field.setBackground(roundRect(Color.WHITE, dp(12), Color.rgb(222,229,236)));
        return field;
    }
    private Button primary(String caption, Runnable action) {
        Button button = new Button(this); button.setAllCaps(false); button.setText(caption); button.setTextColor(Color.WHITE);
        button.setBackground(roundRect(TEAL, dp(13), TEAL)); button.setOnClickListener(v -> action.run()); return button;
    }
    private Button secondary(String caption, Runnable action) {
        Button button = new Button(this); button.setAllCaps(false); button.setText(caption); button.setTextColor(NAVY);
        button.setBackground(roundRect(Color.WHITE, dp(13), Color.rgb(222, 229, 236)));
        button.setOnClickListener(v -> action.run()); return button;
    }
    private View iconPrimary(int iconId, String title, String subtitle, Runnable action) {
        LinearLayout button = row();
        button.setGravity(Gravity.CENTER_VERTICAL);
        button.setPadding(dp(17), dp(8), dp(17), dp(8));
        button.setBackground(roundRect(TEAL, dp(14), TEAL));
        button.setClickable(true); button.setFocusable(true);
        ImageView icon = new ImageView(this); icon.setImageResource(iconId);
        icon.setImageTintList(android.content.res.ColorStateList.valueOf(Color.WHITE));
        button.addView(icon, new LinearLayout.LayoutParams(dp(30), dp(30)));
        LinearLayout copy = column(); copy.setGravity(Gravity.CENTER_VERTICAL); copy.setPadding(dp(13), 0, 0, 0);
        copy.addView(text(title, 15, Color.WHITE, true));
        copy.addView(text(subtitle, 11, Color.rgb(220, 242, 238), false));
        button.addView(copy, new LinearLayout.LayoutParams(0, -2, 1));
        button.setContentDescription(title + ". " + subtitle);
        button.setOnClickListener(v -> action.run());
        return button;
    }
    private TextView text(String value, int size, int color, boolean bold) {
        TextView text = new TextView(this); text.setText(value); text.setTextSize(size); text.setTextColor(color);
        if (bold) text.setTypeface(null, android.graphics.Typeface.BOLD); return text;
    }
    private LinearLayout column() { LinearLayout view = new LinearLayout(this); view.setOrientation(LinearLayout.VERTICAL); return view; }
    private LinearLayout.LayoutParams spaced() { LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, dp(50)); p.topMargin = dp(12); return p; }
    private android.graphics.drawable.GradientDrawable roundRect(int color, int radius, int stroke) {
        android.graphics.drawable.GradientDrawable shape = new android.graphics.drawable.GradientDrawable();
        shape.setColor(color); shape.setCornerRadius(radius); if (stroke != color) shape.setStroke(dp(1), stroke); return shape;
    }
    private int dp(int value) { return (int) (value * getResources().getDisplayMetrics().density + .5f); }

    @Override protected void onDestroy() {
        if (locationListener != null) {
            try { ((LocationManager) getSystemService(LOCATION_SERVICE)).removeUpdates(locationListener); }
            catch (SecurityException ignored) { }
        }
        if (mapView != null) mapView.destroy();
        executor.shutdownNow();
        super.onDestroy();
    }

    @FunctionalInterface private interface SoapCall { RespuestaSoap run() throws Exception; }
    @FunctionalInterface private interface SoapResult { void accept(RespuestaSoap response); }
}
