package net.frygo.findmybuddy;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import android.Manifest;
import android.app.Activity;
import android.content.ContentResolver;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.os.Bundle;
import android.provider.ContactsContract;
import android.provider.ContactsContract.CommonDataKinds.Email;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.AdapterView;
import android.widget.AdapterView.OnItemClickListener;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.SimpleAdapter;
import android.widget.Toast;

import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

public class ContactListActivity extends Activity implements OnItemClickListener {

    SimpleAdapter adapter;
    private static ListView listView;
    EditText inputSearch;
    List<HashMap<String, String>> list = new ArrayList<>();

    private static final int REQUEST_CONTACTS_PERMISSION = 200;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.contactlistview);

        inputSearch = (EditText) findViewById(R.id.search);
        listView = (ListView) findViewById(R.id.listview);
        listView.setOnItemClickListener(this);

        if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_CONTACTS)
                == PackageManager.PERMISSION_GRANTED) {
            loadContacts();
        } else {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.READ_CONTACTS},
                    REQUEST_CONTACTS_PERMISSION);
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions,
                                           int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQUEST_CONTACTS_PERMISSION) {
            if (grantResults.length > 0
                    && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                loadContacts();
            } else {
                Toast.makeText(this, "Contacts permission is required to add buddies",
                        Toast.LENGTH_LONG).show();
                finish();
            }
        }
    }

    private void loadContacts() {
        ContentResolver cr = getContentResolver();
        Cursor phones = cr.query(Email.CONTENT_URI, null, null, null, null);

        if (phones != null) {
            while (phones.moveToNext()) {
                String email = phones.getString(phones.getColumnIndex(Email.DATA));
                String name = phones.getString(phones.getColumnIndex(
                        ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME));
                HashMap<String, String> map = new HashMap<>();
                map.put("name", name);
                map.put("email", email);
                map.put("image", Integer.toString(R.drawable.profile));
                list.add(map);
            }
            phones.close();
        }

        if (!list.isEmpty()) {
            String[] from = new String[]{"name", "email", "image"};
            int[] to = new int[]{R.id.tvname, R.id.tvemail, R.id.image};
            adapter = new SimpleAdapter(this, list, R.layout.item, from, to);
            listView.setAdapter(adapter);
        } else {
            Toast.makeText(getApplicationContext(), "No contact found",
                    Toast.LENGTH_SHORT).show();
        }

        inputSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void onTextChanged(CharSequence cs, int arg1, int arg2, int arg3) {
                if (adapter != null) {
                    adapter.getFilter().filter(cs.toString().trim());
                }
            }

            @Override
            public void beforeTextChanged(CharSequence arg0, int arg1, int arg2, int arg3) {}

            @Override
            public void afterTextChanged(Editable arg0) {}
        });
    }

    @Override
    public void onItemClick(AdapterView<?> listview, View v, int position, long id) {
        String name, email;
        Object o = listview.getItemAtPosition(position);

        String[] a;
        a = o.toString().split("email", o.toString().length());
        String[] Text = a[1].split(",", o.toString().length());
        a = Text[1].split("=", o.toString().length());
        name = a[1].replace("}", "");
        a = Text[0].split("=", o.toString().length());
        email = a[1];

        String url = URL.url + "add_contact.php";
        ArrayList<NameValuePair> nameValuePairs = new ArrayList<>();
        nameValuePairs.add(new NameValuePair("friendemailid", email));
        nameValuePairs.add(new NameValuePair("myemailid",
                new SharedPreference(this).retrievedata("email")));
        GetData obj = new GetData(this, "add_contact", nameValuePairs, name);
        obj.execute(url);
    }

    public void onBackPressed() {
        finish();
    }
}
