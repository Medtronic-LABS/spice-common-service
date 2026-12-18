package com.mdtlabs.coreplatform.commonservice.common;

import tools.jackson.core.JsonParser;
import tools.jackson.databind.DeserializationContext;
import tools.jackson.databind.ValueDeserializer;
import tools.jackson.databind.JsonNode;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import java.util.LinkedList;
import java.util.List;

/**
 * <p>
 * Deserialize the granted authority values in user service.
 * </p>
 *
 * @author Karthick Murugesan Created on Jan 11, 2024
 */
public class CustomAuthorityDeserializer extends ValueDeserializer<Object> {

	/**
	 * <p>
	 * Deserializes the JSON data from the user service into a list of GrantedAuthority objects.
	 * </p>
	 *
	 * @param jsonParser The JsonParser that provides access to the JSON data.
	 * @param deserializationContext The DeserializationContext that provides contextual information during deserialization.
	 * @return A list of GrantedAuthority objects that represent the authorities granted to a user.
	 * 	 */
	@Override
	public Object deserialize(JsonParser jsonParser, DeserializationContext deserializationContext) {
		JsonNode jsonNode = deserializationContext.readTree(jsonParser);
		List<GrantedAuthority> grantedAuthorities = new LinkedList<>();

		for (JsonNode next : jsonNode) {
			JsonNode authority = next.get(Constants.AUTHORITY);
			grantedAuthorities.add(new SimpleGrantedAuthority(authority.asString()));
		}
		return grantedAuthorities;
	}

}
