<isomsg direction="outgoing">
<#macro commonBit>
	<field id="0" value="0200" />
	<field id="2" value="${jsonreq.primaryAccountNumber?left_pad(19, '0')}" />
	<field id="4" value="${(jsonreq.trxAmount!'0')?left_pad(10, '0')+'00'}" />
	<field id="7" value="${jsonreq.localDateTime?datetime("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'")?string('MMddHHmmss')}" />
	<field id="11" value="${jsonreq.systemTraceAuditNumber!}" />
	<field id="12" value="${jsonreq.localDateTime?datetime("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'")?string('HHmmss')}" />
    <field id="13" value="${jsonreq.localDateTime?datetime("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'")?string('MMdd')}" />
	<field id="14" value="${jsonreq.localDateTime?datetime("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'")?string('MMdd')}" />
	<field id="15" value="${jsonreq.localDateTime?datetime("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'")?string('MMdd')}" />
	<field id="30" value="${(jsonreq.adminFee!'0')?left_pad(7, '0')+'00'}" />
	<field id="32" value="${jsonreq.acquiringInstitutionId!}" />
	<field id="37" value="${jsonreq.retrievalReferenceNumber!}" />
	<field id="41" value="${jsonreq.terminalId!}" />
	<field id="42" value="${jsonreq.identificationCode!}" />
	<isomsg id="43">
		<field id="1" value="${jsonreq.terminalOwner?right_pad(22)}" />
		<field id="2" value="${jsonreq.terminalCity?right_pad(13)}" />
		<field id="3" value="${jsonreq.terminalState?right_pad(3)}" />
		<field id="4" value="${jsonreq.terminalCountry?right_pad(2)}" />
	</isomsg>
	<field id="49" value="${jsonreq.currencyCode!}" />
	<isomsg id="62">
		<field id="1" value="${jsonreq.issuerCode?right_pad(3)}" />
		<field id="2" value="${jsonreq.acquirerCode?right_pad(3)}" />
		<field id="3" value="${jsonreq.beneficiaryCode?right_pad(3)}" />
	</isomsg>
	<field id="56" value="${jsonreq.phoneNo}" />
	<field id="102" value="${jsonreq.fromAccountNumber?left_pad(19, '0')}" />
</#macro>
</isomsg>