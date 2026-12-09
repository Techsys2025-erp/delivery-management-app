package uae.synergia.delivery_techsys.pdfviewer;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.TextView;
import android.widget.Toast;

import androidx.core.content.FileProvider;


import com.github.barteksc.pdfviewer.PDFView;

import java.io.File;

import butterknife.BindView;
import butterknife.ButterKnife;
import butterknife.OnClick;
import butterknife.Unbinder;
import uae.synergia.delivery_techsys.BaseActivity;
import uae.synergia.delivery_techsys.R;
import uae.synergia.delivery_techsys.utils.CommonUtil;

public class PdfViewerActivity extends BaseActivity {

    @BindView(R.id.title)
    TextView title;
    @BindView(R.id.pdfView)
    PDFView pdfView;

    private Unbinder unbinder;
    private String url, print_file;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_pdfview);
        unbinder = ButterKnife.bind(this);
        initUI();
    }


    private void initUI() {
        Intent intent = getIntent();
        if (intent != null) {
            url = intent.getStringExtra("url");
            print_file = intent.getStringExtra("print");
        }
        title.setText(getString(R.string.delivery_report));
        if (!TextUtils.isEmpty(url)) {
            pdfView.fromFile(new File(url))
                    .enableDoubletap(true)
                    .defaultPage(0)
                    .autoSpacing(true)
                    .fitEachPage(true)
                    .nightMode(false)
                    .load();
        } else {
            Toast.makeText(getApplicationContext(), getString(R.string.failed_to_generate), Toast.LENGTH_SHORT).show();
            finish();
        }
    }


    @OnClick(R.id.back)
    public void back() {
        finish();
    }

    @OnClick(R.id.share)
    public void share() {
        startActivity(CommonUtil.pdfFileShareIntent(FileProvider.getUriForFile(context,
                context.getPackageName() + ".provider", new File(url))));
    }

    @OnClick(R.id.print)
    public void printPdfFile() {
    }


    @Override
    protected void dispose() {
        if (unbinder != null)
            unbinder.unbind();
    }

    @Override
    protected void print() {

    }


}
