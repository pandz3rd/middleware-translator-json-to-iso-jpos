<#import "base" as baseMsg />
<isomsg>
    <@baseMsg.commonBit />
    <isomsg id="3">
        <field id="1" value="30" />
        <field id="2" value="${jsonreq.accountType}" />
        <field id="3" value="00" />
    </isomsg>
    <isomsg id="48">
        <field id="1" value="${jsonreq.accountNumber?right_pad(20)}" />
        <field id="2" value="${jsonreq.transactionId?right_pad(10)}" />
    </isomsg>
</isomsg>
