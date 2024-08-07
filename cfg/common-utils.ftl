<#function substr str startIdx endIdx defaultValue>
	<#local startZeroBased = startIdx-1>
	<#if str?has_content && str?length gte startZeroBased>
    	<#return str[startZeroBased..*endIdx]?trim>
  	</#if>
  	<#return defaultValue>
</#function>

<#function truncate str startIdx len defaultValue>
	<#if str?has_content>
		<#local expectedStrLength = startIdx+len-1>
		<#if str?length gte expectedStrLength>
			<#return str?substring(startIdx-1, expectedStrLength)?trim>
		<#elseif str?length gte startIdx>
			<#return str?substring(startIdx-1, str?length)?trim>
		</#if>
	</#if>

	<#return defaultValue>
</#function>

<#function truncateUntrim str startIdx len defaultValue>
	<#if str?has_content>
		<#local expectedStrLength = startIdx+len-1>
		<#if str?length gte expectedStrLength>
			<#return str?substring(startIdx-1, expectedStrLength)>
		<#elseif str?length gte startIdx>
			<#return str?substring(startIdx-1, str?length)>
		</#if>
	</#if>

	<#return defaultValue>
</#function>

<#function truncateRest str startIdx defaultValue>
	<#if str?has_content && (str?length) gte startIdx>
		<#return str?substring(startIdx-1, str?length)?trim>
	</#if>

	<#return defaultValue>
</#function>

<#function addDecimal amt padLen>
	<#local len = padLen-2>
	<#return (amt?left_pad(len, '0')+'00')!>
</#function>

<#function removeDecimal amt>
	<#return (amt?number?remove_ending("00"))!>
</#function>

<#function reFormatDate dateStr fromPattern toPattern>
	<#return (dateStr?date(fromPattern)?string(toPattern))!>
</#function>

<#function reFormatDateTime dateTimeStr toPattern>
	<#return (dateStr?datetime("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'")?string(toPattern))!>
</#function>

<#function addZero amt len>
	<#return (amt?left_pad(len, '0'))!>
</#function>

<#function addSpace amt len>
	<#return (amt?right_pad(len))!>
</#function>

<#function removeLeadingZeros val>
	<#return (val?matches("^0+(?!$)")) >
</#function>