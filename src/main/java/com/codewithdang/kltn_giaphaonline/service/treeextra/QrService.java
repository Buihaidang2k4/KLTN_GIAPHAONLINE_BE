package com.codewithdang.kltn_giaphaonline.service.treeextra;

import com.codewithdang.kltn_giaphaonline.config.fe.FrontendProperties;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.qrcode.QRCodeWriter;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.ByteArrayOutputStream;

/** Mã QR dẫn tới trang thông tin một người (người quét vẫn phải đăng nhập). */
@Service
@RequiredArgsConstructor
public class QrService {
    private final TreeExtraAccess access;
    private final FrontendProperties frontend;

    @Transactional(readOnly = true)
    public byte[] personQr(Long personId) {
        TreeExtraAccess.Ctx ctx = access.member(personId);
        String url = frontend.getBaseUrl() + "/family/tree-chart?categoryId="
                + ctx.category().getFamilyCategoryId() + "&person=" + personId;
        try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            MatrixToImageWriter.writeToStream(new QRCodeWriter().encode(url, BarcodeFormat.QR_CODE, 480, 480), "PNG", out);
            return out.toByteArray();
        } catch (Exception e) {
            throw new IllegalStateException("Cannot create QR code", e);
        }
    }
}
