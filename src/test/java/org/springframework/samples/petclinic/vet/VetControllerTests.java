/*
 * Copyright 2012-2025 the original author or authors.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package org.springframework.samples.petclinic.vet;

import java.util.List;
import java.util.Optional;

import org.assertj.core.util.Lists;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.DisabledInNativeImage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.test.context.aot.DisabledInAotMode;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;

import jakarta.servlet.ServletException;

import static org.hamcrest.Matchers.hasProperty;
import static org.hamcrest.Matchers.is;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Test class for the {@link VetController}
 */

@WebMvcTest(VetController.class)
@DisabledInNativeImage
@DisabledInAotMode
class VetControllerTests {

	private static final int TEST_VET_ID = 2;

	@Autowired
	private MockMvc mockMvc;

	@MockitoBean
	private VetRepository vets;

	@MockitoBean
	private SpecialtyRepository specialties;

	private Vet james() {
		Vet james = new Vet();
		james.setFirstName("James");
		james.setLastName("Carter");
		james.setId(1);
		return james;
	}

	private Vet helen() {
		Vet helen = new Vet();
		helen.setFirstName("Helen");
		helen.setLastName("Leary");
		helen.setId(2);
		Specialty radiology = new Specialty();
		radiology.setId(1);
		radiology.setName("radiology");
		helen.addSpecialty(radiology);
		return helen;
	}

	@BeforeEach
	void setup() {
		given(this.vets.findAll()).willReturn(Lists.newArrayList(james(), helen()));
		given(this.vets.findAll(any(Pageable.class)))
			.willReturn(new PageImpl<Vet>(Lists.newArrayList(james(), helen())));
		given(this.vets.findById(TEST_VET_ID)).willReturn(Optional.of(helen()));
		given(this.vets.findById(999)).willReturn(Optional.empty());
		given(this.specialties.findSpecialties()).willReturn(List.of());
	}

	@Test
	void showVetListHtml() throws Exception {

		mockMvc.perform(MockMvcRequestBuilders.get("/vets.html?page=1"))
			.andExpect(status().isOk())
			.andExpect(model().attributeExists("listVets"))
			.andExpect(view().name("vets/vetList"));

	}

	@Test
	void showVetListHtmlDisplaysNamesAsFirstNameLastName() throws Exception {

		mockMvc.perform(MockMvcRequestBuilders.get("/vets.html?page=1"))
			.andExpect(status().isOk())
			.andExpect(content().string(org.hamcrest.Matchers.containsString("James Carter")))
			.andExpect(content().string(org.hamcrest.Matchers.containsString("Helen Leary")));

	}

	@Test
	void showResourcesVetList() throws Exception {
		ResultActions actions = mockMvc.perform(get("/vets").accept(MediaType.APPLICATION_JSON))
			.andExpect(status().isOk());
		actions.andExpect(content().contentType(MediaType.APPLICATION_JSON))
			.andExpect(jsonPath("$.vetList[0].id").value(1));
	}

	@Test
	void initCreationForm() throws Exception {
		mockMvc.perform(get("/vets/new"))
			.andExpect(status().isOk())
			.andExpect(model().attributeExists("vet"))
			.andExpect(view().name("vets/createOrUpdateVetForm"));
	}

	@Test
	void processCreationFormSuccess() throws Exception {
		mockMvc.perform(post("/vets/new").param("firstName", "Sam").param("lastName", "Schultz"))
			.andExpect(status().is3xxRedirection())
			.andExpect(redirectedUrl("/vets.html"));
		verify(this.vets, times(1)).save(any(Vet.class));
	}

	@Test
	void processCreationFormHasErrors() throws Exception {
		mockMvc.perform(post("/vets/new").param("firstName", "Sam").param("lastName", ""))
			.andExpect(status().isOk())
			.andExpect(model().attributeHasErrors("vet"))
			.andExpect(model().attributeHasFieldErrors("vet", "lastName"))
			.andExpect(view().name("vets/createOrUpdateVetForm"));
		verify(this.vets, never()).save(any(Vet.class));
	}

	@Test
	void initUpdateVetForm() throws Exception {
		mockMvc.perform(get("/vets/{vetId}/edit", TEST_VET_ID))
			.andExpect(status().isOk())
			.andExpect(model().attribute("vet", hasProperty("lastName", is("Leary"))))
			.andExpect(model().attribute("vet", hasProperty("firstName", is("Helen"))))
			.andExpect(view().name("vets/createOrUpdateVetForm"));
	}

	@Test
	void initUpdateVetFormForUnknownVetFails() throws Exception {
		assertThrows(ServletException.class,
				() -> mockMvc.perform(get("/vets/{vetId}/edit", 999)).andReturn().getRequest());
	}

	@Test
	void processUpdateVetFormSuccess() throws Exception {
		mockMvc.perform(post("/vets/{vetId}/edit", TEST_VET_ID).param("firstName", "Helen").param("lastName", "Leary"))
			.andExpect(status().is3xxRedirection())
			.andExpect(redirectedUrl("/vets.html"));
		verify(this.vets, times(1)).save(any(Vet.class));
	}

	@Test
	void processUpdateVetFormHasErrors() throws Exception {
		mockMvc.perform(post("/vets/{vetId}/edit", TEST_VET_ID).param("firstName", "").param("lastName", "Leary"))
			.andExpect(status().isOk())
			.andExpect(model().attributeHasErrors("vet"))
			.andExpect(model().attributeHasFieldErrors("vet", "firstName"))
			.andExpect(view().name("vets/createOrUpdateVetForm"));
		verify(this.vets, never()).save(any(Vet.class));
	}

	@Test
	void processDeleteVetSuccess() throws Exception {
		mockMvc.perform(post("/vets/{vetId}/delete", TEST_VET_ID))
			.andExpect(status().is3xxRedirection())
			.andExpect(redirectedUrl("/vets.html"));
		verify(this.vets, times(1)).delete(any(Vet.class));
	}

	@Test
	void processDeleteVetForUnknownVetFails() throws Exception {
		assertThrows(ServletException.class,
				() -> mockMvc.perform(post("/vets/{vetId}/delete", 999)).andReturn().getRequest());
	}

}
