package com.example.productos;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

import android.app.Activity;
import android.os.Bundle;
import android.view.Menu;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

public class MainActivity extends Activity {

	EditText codigoEditText;
	Button buscarButton;
	TextView nombreProductoTextView, precioProductoTextView;
	LinearLayout resultadoLayout;

	Map<String, String> productosMap = new HashMap<String, String>();
	Map<String, String> preciosMap = new HashMap<String, String>();

	@Override
	protected void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		setContentView(R.layout.activity_main);

		codigoEditText = (EditText) findViewById(R.id.codigoEditText);
		buscarButton = (Button) findViewById(R.id.buscarButton);
		nombreProductoTextView = (TextView) findViewById(R.id.nombreProductoTextView);
		precioProductoTextView = (TextView) findViewById(R.id.precioProductoTextView);
		resultadoLayout = (LinearLayout) findViewById(R.id.resultadoLayout);

		cargarProductos();
		cargarPrecios();

		buscarButton.setOnClickListener(new View.OnClickListener() {
			@Override
			public void onClick(View v) {
				String codigo = codigoEditText.getText().toString().trim();
				if (codigo.length() == 0) {
					Toast.makeText(MainActivity.this, "Ingrese un código",
							Toast.LENGTH_SHORT).show();
					return;
				}

				String nombre = productosMap.get(codigo);
				String precio = preciosMap.get(codigo);

				if (nombre != null && precio != null) {
					nombreProductoTextView.setText(nombre);
					precioProductoTextView.setText("PRECIO: " + precio);
					resultadoLayout.setVisibility(View.VISIBLE);
				} else {
					Toast.makeText(MainActivity.this, "Producto no encontrado",
							Toast.LENGTH_SHORT).show();
					resultadoLayout.setVisibility(View.GONE);
				}
			}
		});
	}

	private void cargarProductos() {
		try {
			InputStream is = getAssets().open("productos.csv");
			BufferedReader reader = new BufferedReader(
					new InputStreamReader(is));
			String line;
			boolean firstLine = true;
			while ((line = reader.readLine()) != null) {
				if (firstLine) {
					firstLine = false;
					continue;
				}
				// Usar split(";") para dividir las columnas
				String[] cols = line.split(";");
				if (cols.length >= 2) {
					String codigo = cols[0].trim(); // Eliminar espacios
					String descripcion = cols[1].trim();
					productosMap.put(codigo, descripcion);
				}
			}
			reader.close();
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	private void cargarPrecios() {
		try {
			InputStream is = getAssets().open("precios.csv");
			BufferedReader reader = new BufferedReader(
					new InputStreamReader(is));
			String line;
			boolean firstLine = true;
			SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
			Map<String, Date> fechaMap = new HashMap<String, Date>();

			while ((line = reader.readLine()) != null) {
				if (firstLine) {
					firstLine = false;
					continue;
				}
				// Usar split(";") para dividir las columnas
				String[] cols = line.split(";");
				if (cols.length >= 4) {
					String cod = cols[0].trim(); // Eliminar espacios
					String fechaStr = cols[2].trim();
					String precio = cols[3].trim();

					Date fecha = sdf.parse(fechaStr);
					Date fechaGuardada = fechaMap.get(cod);

					if (fechaGuardada == null || fecha.after(fechaGuardada)) {
						preciosMap.put(cod, precio);
						fechaMap.put(cod, fecha);
					}
				}
			}
			reader.close();
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	@Override
	public boolean onCreateOptionsMenu(Menu menu) {
		getMenuInflater().inflate(R.menu.main, menu);
		return true;
	}
}
