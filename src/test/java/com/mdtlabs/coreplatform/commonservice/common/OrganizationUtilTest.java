package com.mdtlabs.coreplatform.commonservice.common;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.data.redis.core.ListOperations;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.test.util.ReflectionTestUtils;

import com.mdtlabs.coreplatform.commonservice.common.model.entity.Organization;
import com.mdtlabs.coreplatform.commonservice.common.repository.OrganizationRepository;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class OrganizationUtilTest {

    @InjectMocks
    private OrganizationUtil organizationUtil;

    @Mock
    private OrganizationRepository organizationRepository;

    @Mock
    private RedisTemplate<String, Map<Long, List<Long>>> redisTemplate;

    private ListOperations<String, Map<Long, List<Long>>> listOperations;

    @BeforeEach
    @SuppressWarnings("unchecked")
    void setUp() {
        listOperations = mock(ListOperations.class);
        when(redisTemplate.opsForList()).thenReturn(listOperations);
    }

    @Test
    void initiateMap_buildsParentChildHierarchy() {
        List<Organization> organizations = TestDataProvider.getOrganizationList();
        when(organizationRepository.findByIsDeletedFalse()).thenReturn(organizations);

        Map<Long, List<Long>> response = organizationUtil.initiateMap();

        Assertions.assertNotNull(response);
        Assertions.assertEquals(4, response.size());
        Assertions.assertTrue(response.get(TestConstants.ONE).containsAll(List.of(TestConstants.TWO, TestConstants.THREE, TestConstants.FOUR, TestConstants.ONE)));
        Assertions.assertTrue(response.get(TestConstants.TWO).containsAll(List.of(TestConstants.THREE, TestConstants.FOUR, TestConstants.TWO)));
        Assertions.assertTrue(response.get(TestConstants.THREE).containsAll(List.of(TestConstants.FOUR, TestConstants.THREE)));
        Assertions.assertEquals(List.of(TestConstants.FOUR), response.get(TestConstants.FOUR));
    }

    @Test
    void initiateMap_withEmptyOrganizations_returnsEmptyMap() {
        when(organizationRepository.findByIsDeletedFalse()).thenReturn(new ArrayList<>());

        Map<Long, List<Long>> response = organizationUtil.initiateMap();

        Assertions.assertNotNull(response);
        Assertions.assertTrue(response.isEmpty());
    }

    @Test
    void getTenantIds_returnsNestedChildren() {
        ReflectionTestUtils.setField(organizationUtil, "organizationList", TestDataProvider.getOrganizationList());

        List<Long> tenantIds = organizationUtil.getTenantIds(TestConstants.ONE);

        Assertions.assertEquals(List.of(TestConstants.TWO, TestConstants.THREE, TestConstants.FOUR), tenantIds);
    }

    @Test
    void getTenantIds_returnsEmptyWhenNoChildren() {
        ReflectionTestUtils.setField(organizationUtil, "organizationList", TestDataProvider.getOrganizationList());

        List<Long> tenantIds = organizationUtil.getTenantIds(TestConstants.FOUR);

        Assertions.assertNotNull(tenantIds);
        Assertions.assertTrue(tenantIds.isEmpty());
    }

    @Test
    void filterTeanats_byParentId() {
        ReflectionTestUtils.setField(organizationUtil, "organizationList", TestDataProvider.getOrganizationList());

        List<Long> children = organizationUtil.filterTeanats(TestConstants.ONE);

        Assertions.assertEquals(List.of(TestConstants.TWO), children);
    }

    @Test
    void filterTeanats_byParentIdList() {
        ReflectionTestUtils.setField(organizationUtil, "organizationList", TestDataProvider.getOrganizationList());

        List<Long> children = organizationUtil.filterTeanats(List.of(TestConstants.ONE, TestConstants.TWO));

        Assertions.assertEquals(List.of(TestConstants.TWO, TestConstants.THREE), children);
    }

    @Test
    void filterTeanats_ignoresOrganizationsWithNullParent() {
        List<Organization> organizations = TestDataProvider.getOrganizationList();
        ReflectionTestUtils.setField(organizationUtil, "organizationList", organizations);

        List<Long> children = organizationUtil.filterTeanats(TestConstants.FIVE);

        Assertions.assertTrue(children.isEmpty());
    }

    @Test
    void getParentChildTenantMap_fromRedisCache() {
        Map<Long, List<Long>> cachedMap = new HashMap<>();
        cachedMap.put(TestConstants.ONE, List.of(TestConstants.TWO, TestConstants.ONE));
        List<Map<Long, List<Long>>> redisData = new ArrayList<>();
        redisData.add(cachedMap);

        when(listOperations.range(Constants.ORGANIZATION_REDIS_KEY, Constants.ZERO, Constants.ONE))
                .thenReturn(redisData);

        Map<Long, List<Long>> response = organizationUtil.getParentChildTenantMap();

        Assertions.assertEquals(cachedMap, response);
        verify(listOperations).range(Constants.ORGANIZATION_REDIS_KEY, Constants.ZERO, Constants.ONE);
    }

    @Test
    void getParentChildTenantMap_loadsWhenRedisEmpty() {
        List<Organization> organizations = TestDataProvider.getOrganizationList();
        Map<Long, List<Long>> loadedMap = new HashMap<>();
        loadedMap.put(TestConstants.ONE, List.of(TestConstants.TWO, TestConstants.ONE));
        List<Map<Long, List<Long>>> redisAfterLoad = new ArrayList<>();
        redisAfterLoad.add(loadedMap);

        when(organizationRepository.findByIsDeletedFalse()).thenReturn(organizations);
        when(listOperations.range(Constants.ORGANIZATION_REDIS_KEY, Constants.ZERO, Constants.ONE))
                .thenReturn(new ArrayList<>())
                .thenReturn(redisAfterLoad);
        when(listOperations.leftPush(eq(Constants.ORGANIZATION_REDIS_KEY), any())).thenReturn(1L);
        when(redisTemplate.expire(Constants.ORGANIZATION_REDIS_KEY, Constants.ONE, TimeUnit.HOURS)).thenReturn(Boolean.TRUE);

        Map<Long, List<Long>> response = organizationUtil.getParentChildTenantMap();

        Assertions.assertNotNull(response);
        Assertions.assertEquals(loadedMap, response);
        verify(listOperations).leftPush(eq(Constants.ORGANIZATION_REDIS_KEY), any());
        verify(redisTemplate).expire(Constants.ORGANIZATION_REDIS_KEY, Constants.ONE, TimeUnit.HOURS);
    }

    @Test
    void getParentChildTenantMap_loadsWhenRedisRangeFails() {
        List<Organization> organizations = TestDataProvider.getOrganizationList();
        Map<Long, List<Long>> loadedMap = new HashMap<>();
        loadedMap.put(TestConstants.ONE, List.of(TestConstants.TWO));
        List<Map<Long, List<Long>>> redisAfterLoad = new ArrayList<>();
        redisAfterLoad.add(loadedMap);

        when(organizationRepository.findByIsDeletedFalse()).thenReturn(organizations);
        when(listOperations.range(Constants.ORGANIZATION_REDIS_KEY, Constants.ZERO, Constants.ONE))
                .thenThrow(new RuntimeException("redis unavailable"))
                .thenReturn(redisAfterLoad);
        when(listOperations.leftPush(anyString(), any())).thenReturn(1L);
        when(redisTemplate.expire(anyString(), anyLong(), any(TimeUnit.class))).thenReturn(Boolean.TRUE);

        Map<Long, List<Long>> response = organizationUtil.getParentChildTenantMap();

        Assertions.assertEquals(loadedMap, response);
    }

    @Test
    void getParentChildTenantMap_whenLoadRedisFails_throwsIndexOutOfBounds() {
        when(listOperations.range(Constants.ORGANIZATION_REDIS_KEY, Constants.ZERO, Constants.ONE))
                .thenReturn(new ArrayList<>());
        when(organizationRepository.findByIsDeletedFalse()).thenThrow(new RuntimeException("db unavailable"));

        Assertions.assertThrows(IndexOutOfBoundsException.class, () -> organizationUtil.getParentChildTenantMap());
    }
}
