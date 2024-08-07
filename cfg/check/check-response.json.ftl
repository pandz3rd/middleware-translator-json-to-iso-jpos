<#import "common-utils" as commonUtils />
{
    "status": "${rc.status}",
    "message": "${rc.description}",
    "responseCode": "${(isoresp.bit39)!}",
    "data": {
        "accountNumber": "${(commonUtils.truncate((isoresp.bit48)!, 1, 3, '')?trim)!}"
    }
}

