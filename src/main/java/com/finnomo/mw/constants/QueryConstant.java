package com.finnomo.mw.constants;

public final class QueryConstant {
	

	public static final String FC_PROFILE_USERNAME_MATCHING_QUERY = "select \n" + "  customer_id as organisationCode, \n"
			+ "  merchant_type as merchantType, \n" + "  user_sub_type as userSubType, \n"
			+ "  creator_merchant_code as creatorMerchantCode, \n" + "  full_name as name\n" + "from \n" + "  (\n"
			+ "    select \n" + "      customer_id, \n" + "      merchant_type, \n" + "      user_sub_type, \n"
			+ "      creator_merchant_code, \n" + "      (\n" + "        CASE WHEN middle_name IS NOT NULL \n"
			+ "        AND last_name IS NOT NULL THEN (\n"
			+ "          first_name || ' ' || middle_name || ' ' || last_name\n"
			+ "        ) WHEN middle_name IS NOT NULL THEN (first_name || ' ' || middle_name) WHEN last_name IS NOT NULL THEN (first_name || ' ' || last_name) ELSE first_name END\n"
			+ "      ) as full_name \n" + "    from \n" + "      fc_profile\n" + "  ) test \n" + "where \n"
			+ "  upper(test.full_name) like upper(':userName%')";
	public static final String FC_PROFILE_USERNAME_AND_CREATOR_MERCHANT_CODE_MATCHING_QUERY = "select \n"
			+ "  customer_id as organisationCode, \n" + "  merchant_type as merchantType, \n"
			+ "  user_sub_type as userSubType, \n" + "  creator_merchant_code as creatorMerchantCode, \n"
			+ "  full_name as name\n" + "from \n" + "  (\n" + "    select \n" + "      customer_id, \n"
			+ "      merchant_type, \n" + "      user_sub_type, \n" + "      creator_merchant_code, \n" + "      (\n"
			+ "        CASE WHEN middle_name IS NOT NULL \n" + "        AND last_name IS NOT NULL THEN (\n"
			+ "          first_name || ' ' || middle_name || ' ' || last_name\n"
			+ "        ) WHEN middle_name IS NOT NULL THEN (first_name || ' ' || middle_name) WHEN last_name IS NOT NULL THEN (first_name || ' ' || last_name) ELSE first_name END\n"
			+ "      ) as full_name \n" + "    from \n" + "      fc_profile\n" + "  ) test \n" + "where \n"
			+ "creator_merchant_code=':creatorMerchantCode' and  upper(test.full_name) like upper(':userName%')";
	

}

