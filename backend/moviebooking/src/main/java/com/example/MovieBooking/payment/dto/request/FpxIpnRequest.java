package com.example.MovieBooking.payment.dto.request;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class FpxIpnRequest {

    private String fpx_msgType;

    private String fpx_msgToken;

    private String fpx_fpxTxnId;

    private String fpx_sellerExOrderNo;

    private String fpx_fpxTxnTime;

    private String fpx_sellerTxnTime;

    private String fpx_sellerOrderNo;

    private String fpx_sellerId;

    private String fpx_txnCurrency;

    private String fpx_txnAmount;

    private String fpx_checkSum;

    private String fpx_buyerName;

    private String fpx_buyerBankId;

    private String fpx_buyerBankBranch;

    private String fpx_buyerId;

    private String fpx_makerName;

    private String fpx_buyerIban;

    private String fpx_debitAuthCode;

    private String fpx_debitAuthNo;

    private String fpx_creditAuthCode;

    private String fpx_creditAuthNo;

    private String as_sfid;

    private String as_fid;

    private String fpx_debitAuthCodeString;

    private String fpx_creditAuthCodeString;

    private String bankName;

    private String tid;

    private String mobiLink;

    private String redirectUrl;

    private String date;

    private String time;

    private String merchantName;

    private String fpxMobiliteTID;

    private String service;

    private String subMID;
}